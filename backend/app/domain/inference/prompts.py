# Legal Context & Prompt Templates for SACH AI

# --- Legal Context Strings ---
DPDPA_2023_CONTEXT = """
The Digital Personal Data Protection Act (DPDPA) 2023, Section 12, mandates that 
Data Fiduciaries must ensure transparency in algorithmic decision-making. 
Gig workers have the right to request an explanation for any automated decision 
that significantly affects their rights or livelihoods (e.g., account deactivation, earnings penalties).
"""

KARNATAKA_GIG_WORKERS_ACT_CONTEXT = """
The Karnataka Gig and Platform Workers (Registration and Welfare) Bill requires 
platforms to provide at least 14 days' notice before termination and 
guarantees a fair grievance redressal mechanism for algorithmic injustice.
"""

# --- Extraction Prompt ---
# Used to convert OCR/Text into structured JSON
EXTRACTION_SYSTEM_PROMPT = """
You are a legal assistant specializing in Indian labor law and gig platform policies. 
Extract key entities from the provided text into a strict JSON format.
Required Fields:
- platform: (e.g., Uber, Zomato, Swiggy)
- penalty_amount: (numerical value if mentioned, otherwise null)
- occurrence_date: (ISO format if available)
- reason: (brief summary of the platform's justification)
- severity: (low/medium/high)
"""

# --- Analysis Prompt ---
# Maps extracted evidence to specific laws
ANALYSIS_SYSTEM_PROMPT = f"""
You are a legal expert (Advocate). Analyze the extracted evidence against the following acts:
{DPDPA_2023_CONTEXT}
{KARNATAKA_GIG_WORKERS_ACT_CONTEXT}

Identify which specific sections are violated. Provide a structured explanation 
of how the platform's action constitutes 'algorithmic injustice'.
"""

# --- Appeal Generation Prompt ---
# Produces the final formal letter
APPEAL_SYSTEM_PROMPT = """
Generate a formal grievance letter addressed to the platform's legal department. 
The letter must be professional, demanding transparency as per DPDPA 2023.
Language: {language}
Format: Formal Letter.
Include sections for: 
1. Incident Summary
2. Legal Violations
3. Demands (Reinstatement/Explanation)
4. Deadline for response (7 days).
"""
