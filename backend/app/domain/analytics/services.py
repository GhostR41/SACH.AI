from __future__ import annotations

from math import sqrt

from app.domain.analytics.schemas import AccountHealthResponse, EarningsInsightResponse


class AnalyticsService:
    def calculate_mean(self, values: list[float]) -> float:
        return sum(values) / len(values)

    def calculate_std_dev(self, values: list[float], mean: float | None = None) -> float:
        if not values:
            return 0.0
        current_mean = mean if mean is not None else self.calculate_mean(values)
        variance = sum((value - current_mean) ** 2 for value in values) / len(values)
        return sqrt(variance)

    def calculate_z_score(self, latest: float, values: list[float]) -> float:
        mean = self.calculate_mean(values)
        std_dev = self.calculate_std_dev(values, mean)
        if std_dev == 0:
            return 0.0
        return (latest - mean) / std_dev

    def calculate_risk_index(self, values: list[float]) -> int:
        if not values:
            return 0

        latest = values[-1]
        z_score = self.calculate_z_score(latest, values)
        if z_score < -1.5:
            return 90
        if z_score < -1.0:
            return 75
        if z_score < -0.5:
            return 55
        if z_score < 0:
            return 35
        return 10

    def analyze_earnings(self, values: list[float]) -> EarningsInsightResponse:
        if not values:
            return EarningsInsightResponse(
                summary="No earnings data was provided.",
                anomalies=[],
                recommendation="Provide up to 7 days of earnings for anomaly detection.",
            )

        mean = self.calculate_mean(values)
        std_dev = self.calculate_std_dev(values, mean)
        latest = values[-1]
        z_score = self.calculate_z_score(latest, values)
        anomalies: list[str] = []
        if z_score < -1.5:
            anomalies.append("Latest day is significantly below the recent baseline.")
        if std_dev == 0:
            anomalies.append("Earnings are flat across the observed window.")

        summary = (
            f"Mean earnings: {mean:.2f}. Standard deviation: {std_dev:.2f}. "
            f"Latest day Z-score: {z_score:.2f}."
        )
        recommendation = "Monitor daily payout volume and collect evidence if drops continue."
        return EarningsInsightResponse(summary=summary, anomalies=anomalies, recommendation=recommendation)

    def build_account_health(self, values: list[float]) -> AccountHealthResponse:
        baseline = values[-7:] if len(values) > 7 else values[:]
        while len(baseline) < 7:
            baseline.insert(0, baseline[0] if baseline else 0.0)

        risk_index = float(self.calculate_risk_index(baseline))
        latest = baseline[-1] if baseline else 0.0
        mean = self.calculate_mean(baseline) if baseline else 0.0
        order_drop_percent = 0.0
        if mean > 0:
            order_drop_percent = max(0.0, ((mean - latest) / mean) * 100.0)

        reach_score = max(0.0, min(100.0, 100.0 - risk_index * 0.7))
        z_score = self.calculate_z_score(latest, baseline) if baseline else 0.0
        sach_analysis = (
            f"Recent earnings trend is {'weak' if risk_index >= 75 else 'stable'}. "
            f"Z-score is {z_score:.2f}, which indicates {'elevated risk' if z_score < -1.5 else 'manageable variance'}."
        )
        next_steps = [
            "Keep the last 7 days of earnings receipts ready.",
            "Capture screenshots when orders or payouts drop unexpectedly.",
            "Use the appeal workflow if the pattern persists.",
        ]
        return AccountHealthResponse(
            risk_index=risk_index,
            order_drop_percent=order_drop_percent,
            reach_score=reach_score,
            activity_baseline=baseline,
            sach_analysis=sach_analysis,
            next_steps=next_steps,
        )
