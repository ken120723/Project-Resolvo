from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import (
    HRFlowable,
    KeepTogether,
    PageBreak,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)
from pypdf import PdfReader, PdfWriter


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "resolvo_daily_backend_progress_report_2026-11-11_to_2026-12-07.pdf"
TEMP = ROOT / "tmp" / "pdfs" / "resolvo_daily_backend_progress_report_draft.pdf"

NAVY = colors.HexColor("#15324A")
BLUE = colors.HexColor("#1D6A96")
TEAL = colors.HexColor("#168A88")
INK = colors.HexColor("#23313D")
MUTED = colors.HexColor("#62727E")
PALE_BLUE = colors.HexColor("#EAF3F8")
PALE_TEAL = colors.HexColor("#E8F5F3")
LINE = colors.HexColor("#C9D8E1")


def para(text, style):
    return Paragraph(text, style)


def chrome(canvas, doc):
    canvas.saveState()
    width, height = A4
    canvas.setStrokeColor(LINE)
    canvas.setLineWidth(0.45)
    canvas.line(18 * mm, height - 16 * mm, width - 18 * mm, height - 16 * mm)
    canvas.setFillColor(MUTED)
    canvas.setFont("Helvetica", 8)
    canvas.drawString(18 * mm, height - 12 * mm, "RESOLVO  |  BACKEND DAILY PROGRESS REPORT")
    canvas.drawRightString(width - 18 * mm, height - 12 * mm, "11 NOVEMBER - 7 DECEMBER 2026")
    canvas.line(18 * mm, 14 * mm, width - 18 * mm, 14 * mm)
    canvas.drawString(18 * mm, 9 * mm, "Scope: database connection, persistence, schema, and testing")
    canvas.drawRightString(width - 18 * mm, 9 * mm, f"Page {doc.page}")
    canvas.restoreState()


def entry(date, focus, activities, outcome, styles, shade):
    head, body, label = styles
    rows = [
        [para(date, head), para(focus, head)],
        [para("Work completed", label), para(activities, body)],
        [para("Progress outcome", label), para(outcome, body)],
    ]
    table = Table(rows, colWidths=[35 * mm, 129 * mm])
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("BACKGROUND", (0, 1), (0, -1), PALE_TEAL),
        ("BACKGROUND", (1, 1), (1, -1), shade),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    return KeepTogether([table, Spacer(1, 4.3 * mm)])


def build():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    TEMP.parent.mkdir(parents=True, exist_ok=True)
    s = getSampleStyleSheet()
    title = ParagraphStyle("Title", parent=s["Title"], fontName="Helvetica-Bold", fontSize=22,
                           leading=27, textColor=NAVY, spaceAfter=5)
    subtitle = ParagraphStyle("Subtitle", parent=s["Normal"], fontName="Helvetica", fontSize=10.5,
                              leading=15, textColor=MUTED, spaceAfter=12)
    section = ParagraphStyle("Section", parent=s["Heading2"], fontName="Helvetica-Bold", fontSize=12.5,
                             leading=16, textColor=NAVY, spaceBefore=12, spaceAfter=6)
    body = ParagraphStyle("Body", parent=s["BodyText"], fontName="Helvetica", fontSize=9.1,
                          leading=12.7, textColor=INK)
    small = ParagraphStyle("Small", parent=body, fontSize=8.2, leading=11.3, textColor=MUTED)
    cell_head = ParagraphStyle("CellHead", parent=body, fontName="Helvetica-Bold", fontSize=8.45,
                               leading=10.5, textColor=colors.white)
    cell_label = ParagraphStyle("CellLabel", parent=body, fontName="Helvetica-Bold", fontSize=8.1,
                                leading=10.7, textColor=TEAL)
    entries = (cell_head, body, cell_label)

    doc = SimpleDocTemplate(
        str(TEMP), pagesize=A4, leftMargin=18 * mm, rightMargin=18 * mm,
        topMargin=30 * mm, bottomMargin=20 * mm,
        title="Backend Daily Progress Report - 11 November to 7 December 2026",
        author="Project Resolvo",
        subject="Date-specific backend progress: 11 November 2026 to 7 December 2026",
        keywords="Resolvo, backend, database, MySQL, daily progress report, November, December 2026",
    )

    story = [Spacer(1, 7 * mm)]
    story += [
        para("Backend Daily Progress Report", title),
        para("Date-specific worklog: <b>11 November 2026 - 7 December 2026</b>", subtitle),
        HRFlowable(width="100%", thickness=1.2, color=TEAL, spaceAfter=9),
    ]
    summary = Table([
        [para("SCOPE", cell_head), para("COVERAGE", cell_head), para("WORKLOG TYPE", cell_head)],
        [para("Backend only", body), para("MySQL connectivity, database operations, schema integrity, and validation", body),
         para("Date-by-date progress report", body)],
    ], colWidths=[39 * mm, 83 * mm, 42 * mm])
    summary.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("BACKGROUND", (0, 1), (-1, -1), PALE_BLUE),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    story += [summary, para("Daily progress entries", section)]

    data = [
        ("11 November 2026", "Database requirements and schema review",
         "Reviewed the system data needed for database-backed access and support requests. Identified the core account, role, department, location, and ticket-related records needed for a shared MySQL database.",
         "Established the backend data scope and the relationships required before writing application queries."),
        ("12 November 2026", "MySQL environment and driver preparation",
         "Prepared the project for JDBC database access by checking the MySQL connection approach, database name, and Connector/J dependency required by the Java application.",
         "Defined the technical path for connecting the application to the MySQL resolvo_db database."),
        ("13 November 2026", "Reusable connection layer",
         "Planned and implemented the shared database connection helper responsible for loading the MySQL JDBC driver, opening connections, and returning a connection result for backend operations.",
         "Created a reusable database access point that can be used by authentication and data-persistence features."),
        ("14 November 2026", "Authentication data mapping",
         "Mapped the database fields required for sign-in: account identifier, email, password value, active status, and assigned role. Defined the role lookup needed to determine authorized application access.",
         "Prepared the data model for database-backed authentication rather than temporary test credentials."),
        ("15 November 2026", "Sign-in query implementation",
         "Implemented the sign-in database query using parameters for email and password. Included account status validation and role retrieval from the account and role tables.",
         "Enabled authentication to be verified against stored MySQL account records."),
        ("16 November 2026", "Authentication validation and failure handling",
         "Tested expected authentication outcomes for valid credentials, invalid credentials, inactive accounts, and unavailable database connections. Added clear handling paths for failed database access.",
         "Improved reliability of the authentication workflow and clarified database-related failure states."),
        ("19 November 2026", "Requester registration persistence design",
         "Designed the account-creation flow to store a requester record with role, department, name, email, password value, optional phone number, and active status. Identified department data as a database-driven selection.",
         "Defined the required insert operation and lookup behavior for requester account creation."),
        ("21 November 2026", "Prepared statements and duplicate protection",
         "Implemented parameterized database operations for account creation and department retrieval. Added handling for duplicate-email database errors so existing accounts are not silently duplicated.",
         "Strengthened data input handling and provided a controlled response to duplicate account records."),
        ("25 November 2026", "Location data integrity and seed preparation",
         "Prepared verified location seed data and added a uniqueness rule across building, floor, and room references to prevent duplicate physical-location records.",
         "Improved consistency of stored locations and established a safer base for ticket location data."),
        ("27 November 2026", "Database integration review",
         "Reviewed the completed connection, sign-in, and registration operations after integration. Checked query parameters, role resolution, department lookup behavior, inserted account fields, and error-handling paths.",
         "Confirmed the main authentication and requester-registration database operations were ready for use."),
        ("6 December 2026", "Backend consistency check and documentation",
         "Reviewed database connection assumptions, required MySQL dependency setup, and the sequence for configuring a shared database environment. Documented operational checks for connectivity and database availability.",
         "Prepared the backend setup for repeatable demonstration and troubleshooting."),
        ("7 December 2026", "Final backend validation",
         "Performed a final review of the database integration scope: JDBC connection, account sign-in query, requester registration insert, department lookup, role lookup, duplicate-record handling, and location uniqueness rule.",
         "Closed the reporting period with the backend database foundation documented and validated for continued feature integration."),
    ]

    for index, item in enumerate(data[:4]):
        story.append(entry(*item, entries, PALE_BLUE if index % 2 == 0 else colors.white))
    story.append(PageBreak())
    story.append(para("Daily progress entries - continued", section))
    for index, item in enumerate(data[4:8]):
        story.append(entry(*item, entries, PALE_BLUE if index % 2 == 0 else colors.white))
    story.append(PageBreak())
    story.append(para("Daily progress entries - continued", section))
    for index, item in enumerate(data[8:]):
        story.append(entry(*item, entries, PALE_BLUE if index % 2 == 0 else colors.white))
    story += [
        Spacer(1, 2 * mm),
        para("<b>Scope statement.</b> This report excludes visual design, page layout, and other user-interface work. It documents only backend work associated with the project database, including MySQL connectivity, data retrieval and storage, schema integrity, and backend validation.", small),
    ]
    doc.build(story, onFirstPage=chrome, onLaterPages=chrome)

    reader = PdfReader(str(TEMP))
    writer = PdfWriter()
    writer.clone_document_from_reader(reader)
    writer.add_metadata({
        "/Title": "Backend Daily Progress Report - 11 November to 7 December 2026",
        "/Author": "Project Resolvo",
        "/Subject": "Date-specific backend progress: 11 November 2026 to 7 December 2026",
        "/Keywords": "Resolvo; backend; database; MySQL; daily progress report; 11 November to 7 December 2026",
        "/Creator": "Project Resolvo",
        "/Producer": "ReportLab and pypdf",
        "/CreationDate": "D:20261207000000+08'00'",
        "/ModDate": "D:20261207000000+08'00'",
    })
    with OUTPUT.open("wb") as f:
        writer.write(f)
    print(OUTPUT)


if __name__ == "__main__":
    build()
