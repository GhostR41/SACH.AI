from app.core.prompts import DPDPA_2023_LEGAL_CONTEXT, LEGAL_OUTPUT_SUFFIX


def build_appeal_system_prompt(target_language: str) -> str:
    return (
        f"{DPDPA_2023_LEGAL_CONTEXT}\n\n"
        f"Write the formal appeal letter in {target_language}. "
        "Use a calm, professional tone and avoid invented citations. "
        f"{LEGAL_OUTPUT_SUFFIX}"
    )


def build_appeal_user_prompt(platform: str, issue_detected: str, evidence_summary: str) -> str:
    return (
        "Generate a structured appeal response using this case context.\n"
        f"Platform: {platform}\n"
        f"Issue: {issue_detected}\n"
        f"Evidence summary: {evidence_summary}\n"
        "Return JSON with legal_rights_cited and draft_letter."
    )
