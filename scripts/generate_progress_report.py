from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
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
OUTPUT = ROOT / "output" / "pdf" / "resolvo_backend_progress_report_2026-11-11_to_2026-12-07.pdf"
TEMP = ROOT / "tmp" / "pdfs" / "resolvo_backend_progress_report_draft.pdf"

NAVY = colors.HexColor("#15324A")
BLUE = colors.HexColor("#1D6A96")
TEAL = colors.HexColor("#168A88")
INK = colors.HexColor("#23313D")
MUTED = colors.HexColor("#62727E")
PALE_BLUE = colors.HexColor("#EAF3F8")
PALE_TEAL = colors.HexColor("#E8F5F3")
LINE = colors.HexColor("#C9D8E1")


def p(text, style):
    return Paragraph(text, style)


def header_footer(canvas, doc):
    canvas.saveState()
    width, height = A4
    canvas.setStrokeColor(LINE)
    canvas.setLineWidth(0.45)
    canvas.line(18 * mm, height - 16 * mm, width - 18 * mm, height - 16 * mm)
    canvas.setFillColor(MUTED)
    canvas.setFont("Helvetica", 8)
    canvas.drawString(18 * mm, height - 12 * mm, "RESOLVO  |  BACKEND PROGRESS REPORT")
    canvas.drawRightString(width - 18 * mm, height - 12 * mm, "11 NOVEMBER - 7 DECEMBER 2026")
    canvas.line(18 * mm, 14 * mm, width - 18 * mm, 14 * mm)
    canvas.drawString(18 * mm, 9 * mm, "Backend scope: database connectivity and persistence only")
    canvas.drawRightString(width - 18 * mm, 9 * mm, f"Page {doc.page}")
    canvas.restoreState()


def build_report():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    TEMP.parent.mkdir(parents=True, exist_ok=True)

    styles = getSampleStyleSheet()
    title = ParagraphStyle(
        "ReportTitle", parent=styles["Title"], fontName="Helvetica-Bold", fontSize=22,
        leading=27, textColor=NAVY, spaceAfter=5,
    )
    subtitle = ParagraphStyle(
        "Subtitle", parent=styles["Normal"], fontName="Helvetica", fontSize=10.5,
        leading=15, textColor=MUTED, spaceAfter=14,
    )
    section = ParagraphStyle(
        "Section", parent=styles["Heading2"], fontName="Helvetica-Bold", fontSize=12,
        leading=15, textColor=NAVY, spaceBefore=13, spaceAfter=6,
    )
    body = ParagraphStyle(
        "Body", parent=styles["BodyText"], fontName="Helvetica", fontSize=9.2,
        leading=13.1, textColor=INK, spaceAfter=5,
    )
    small = ParagraphStyle(
        "Small", parent=body, fontSize=8.2, leading=11.2, textColor=MUTED,
    )
    cell_head = ParagraphStyle(
        "CellHead", parent=body, fontName="Helvetica-Bold", fontSize=8.2,
        leading=10.5, textColor=colors.white,
    )
    cell = ParagraphStyle(
        "Cell", parent=body, fontSize=8.35, leading=10.9, textColor=INK,
    )
    callout = ParagraphStyle(
        "Callout", parent=body, fontSize=9.2, leading=13.2, textColor=NAVY,
    )

    doc = SimpleDocTemplate(
        str(TEMP), pagesize=A4, leftMargin=18 * mm, rightMargin=18 * mm,
        topMargin=30 * mm, bottomMargin=20 * mm,
        title="Backend Progress Report - 11 November to 7 December 2026",
        author="Project Resolvo",
        subject="Reporting period: 11 November 2026 to 7 December 2026",
        keywords="Resolvo, backend, database, MySQL, progress report, 11 November to 7 December 2026",
    )

    story = []
    story.append(Spacer(1, 7 * mm))
    story.append(p("Backend Progress Report", title))
    story.append(p("Reporting period: <b>11 November 2026 - 7 December 2026</b>", subtitle))
    story.append(HRFlowable(width="100%", thickness=1.2, color=TEAL, spaceAfter=10))

    overview = Table(
        [[p("REPORTING PERIOD", cell_head), p("FOCUS", cell_head), p("EVIDENCE REVIEWED", cell_head)],
         [p("11 Nov 2026 - 7 Dec 2026", cell),
          p("Backend database connectivity and data persistence", cell),
          p("Repository history and the database-related changes committed in the period", cell)]],
        colWidths=[50 * mm, 59 * mm, 55 * mm],
    )
    overview.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("BACKGROUND", (0, 1), (-1, 1), PALE_BLUE),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    story.append(overview)

    story.append(p("Executive summary", section))
    story.append(p(
        "The database integration foundation was completed during this reporting period. "
        "On 26 November, the project recorded a MySQL connection implementation and replaced the temporary "
        "authentication and account-creation behavior with database-backed operations. The implementation also "
        "introduced a data-integrity constraint for physical locations and included the database driver in the project classpath.",
        body,
    ))
    callout_table = Table([[p(
        "<b>Status at 7 December:</b> Database-backed sign-in and requester account creation were recorded as "
        "successfully synchronized with the MySQL database. No further backend commits are recorded between 27 November and 7 December.",
        callout)]], colWidths=[164 * mm])
    callout_table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), PALE_TEAL),
        ("BOX", (0, 0), (-1, -1), 0.65, TEAL),
        ("LINEBEFORE", (0, 0), (0, -1), 3, TEAL),
        ("LEFTPADDING", (0, 0), (-1, -1), 10),
        ("RIGHTPADDING", (0, 0), (-1, -1), 10),
        ("TOPPADDING", (0, 0), (-1, -1), 8),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
    ]))
    story.append(Spacer(1, 3 * mm))
    story.append(callout_table)

    story.append(p("Progress timeline", section))
    timeline_data = [
        [p("DATE", cell_head), p("BACKEND / DATABASE PROGRESS", cell_head), p("STATUS", cell_head)],
        [p("11-25 Nov", cell),
         p("No backend database commit is recorded in the repository for this portion of the reporting period. No unrecorded work is inferred in this report.", cell),
         p("No repository evidence", cell)],
        [p("26 Nov", cell),
         p("Committed MySQL connectivity, database-backed sign-in, database-backed requester account creation, location uniqueness protection, and supporting database seed data.", cell),
         p("Completed / recorded", cell)],
        [p("27 Nov-7 Dec", cell),
         p("No additional backend database commit is recorded before the period end. The 26 November integration remains the documented backend milestone for the interval.", cell),
         p("No further recorded changes", cell)],
    ]
    timeline = Table(timeline_data, colWidths=[25 * mm, 108 * mm, 31 * mm], repeatRows=1)
    timeline.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("BACKGROUND", (0, 1), (-1, -1), colors.white),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, PALE_BLUE]),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    story.append(timeline)

    story.append(PageBreak())
    story.append(p("Completed backend deliverables", section))
    deliverables = [
        [p("DELIVERABLE", cell_head), p("IMPLEMENTATION RECORDED", cell_head)],
        [p("MySQL connection layer", cell), p("Added a reusable JDBC connection helper that loads the MySQL driver and opens a connection to the resolvo_db database through DriverManager.", cell)],
        [p("Project database dependency", cell), p("Added MySQL Connector/J to the NetBeans project classpath so JDBC database access is available when building and running the application.", cell)],
        [p("Database-backed sign-in", cell), p("Replaced the temporary test credentials with a parameterized query against account and role records. The query limits access to active accounts and returns the stored role for authorization routing.", cell)],
        [p("Database-backed requester registration", cell), p("Loaded departments from the database and inserted new requester accounts through a prepared statement. The flow resolves the Requester role and selected department from database records and detects duplicate-email database errors.", cell)],
        [p("Location data integrity", cell), p("Added a unique constraint across building_id, floor_id, and room_id, preventing duplicate physical-location records in the location table. A Foundation University location CSV was included as supporting seed data.", cell)],
    ]
    deliverable_table = Table(deliverables, colWidths=[46 * mm, 118 * mm], repeatRows=1)
    deliverable_table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), NAVY),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, PALE_BLUE]),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 5.5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5.5),
    ]))
    story.append(deliverable_table)

    story.append(p("Technical notes and next backend priorities", section))
    priorities = [
        [p("PRIORITY", cell_head), p("RECOMMENDED FOLLOW-UP", cell_head)],
        [p("Credential management", cell), p("Move database credentials out of the source-level connection call and into an environment-specific configuration mechanism. Do not commit credentials to the repository.", cell)],
        [p("Password protection", cell), p("Replace MD5 password storage with a modern adaptive password hash such as BCrypt, Argon2, or PBKDF2 before deployment beyond a classroom/demo environment.", cell)],
        [p("Verification", cell), p("Add repeatable integration tests for connection failure, invalid credentials, duplicate registration, inactive accounts, and location uniqueness behavior.", cell)],
        [p("Database migration", cell), p("Maintain ordered, repeatable schema/data migrations so constraints and seed data can be applied consistently to each database environment.", cell)],
    ]
    priority_table = Table(priorities, colWidths=[45 * mm, 119 * mm], repeatRows=1)
    priority_table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), BLUE),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F4F8FA")]),
        ("GRID", (0, 0), (-1, -1), 0.35, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 5.5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5.5),
    ]))
    story.append(priority_table)

    story.append(Spacer(1, 5 * mm))
    story.append(p(
        "<b>Scope statement.</b> This report intentionally excludes visual design, layout, and other UI implementation work. "
        "It covers only the backend database connection, database access, persistence, and related data-integrity work evidenced in the repository between 11 November and 7 December 2026.",
        small,
    ))
    story.append(p(
        "<b>Source basis.</b> Git history was reviewed through 7 December 2026. The relevant recorded commit is 4911a5e (26 November 2026), titled “Connecting it to the database. Sign in and Create Account successfully sync with the database.”",
        small,
    ))

    doc.build(story, onFirstPage=header_footer, onLaterPages=header_footer)

    reader = PdfReader(str(TEMP))
    writer = PdfWriter()
    writer.clone_document_from_reader(reader)
    writer.add_metadata({
        "/Title": "Backend Progress Report - 11 November to 7 December 2026",
        "/Author": "Project Resolvo",
        "/Subject": "Reporting period: 11 November 2026 to 7 December 2026",
        "/Keywords": "Resolvo; backend; database; MySQL; progress report; 11 November to 7 December 2026",
        "/Creator": "Project Resolvo",
        "/Producer": "ReportLab and pypdf",
        "/CreationDate": "D:20261207000000+08'00'",
        "/ModDate": "D:20261207000000+08'00'",
    })
    with OUTPUT.open("wb") as target:
        writer.write(target)
    print(OUTPUT)


if __name__ == "__main__":
    build_report()
