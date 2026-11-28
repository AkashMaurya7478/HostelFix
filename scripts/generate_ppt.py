import sys
import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE

def create_deck(output_path="HostelFix_Project_Presentation.pptx"):
    prs = Presentation()
    # Set 16:9 widescreen layout (13.333 x 7.5 inches)
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank_layout = prs.slide_layouts[6]

    # Color Palette Definitions
    DARK_BG = RGBColor(15, 23, 42)          # Slate 900
    DARK_CARD = RGBColor(30, 41, 59)        # Slate 800
    LIGHT_BG = RGBColor(248, 250, 252)      # Slate 50
    WHITE = RGBColor(255, 255, 255)
    PRIMARY_BLUE = RGBColor(37, 99, 235)    # Blue 600
    TEAL_ACCENT = RGBColor(13, 148, 136)    # Teal 600
    EMERALD_GREEN = RGBColor(16, 185, 129)  # Emerald 500
    AMBER_ACCENT = RGBColor(245, 158, 11)   # Amber 500
    TEXT_DARK = RGBColor(15, 23, 42)        # Slate 900
    TEXT_MUTED = RGBColor(71, 85, 105)      # Slate 600
    TEXT_LIGHT_MUTED = RGBColor(148, 163, 184) # Slate 400
    CARD_BG = RGBColor(255, 255, 255)
    CARD_BORDER = RGBColor(226, 232, 240)   # Slate 200

    def add_bg_color(slide, color):
        rect = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, Inches(13.333), Inches(7.5))
        rect.fill.solid()
        rect.fill.fore_color.rgb = color
        rect.line.fill.background()
        return rect

    def add_header(slide, tag_text, title_text, dark_mode=False):
        # Category Tag / Chip
        tag_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.45), Inches(11.7), Inches(0.4))
        tf_tag = tag_box.text_frame
        tf_tag.word_wrap = True
        p_tag = tf_tag.paragraphs[0]
        p_tag.text = tag_text.upper()
        p_tag.font.size = Pt(11)
        p_tag.font.bold = True
        p_tag.font.color.rgb = PRIMARY_BLUE if not dark_mode else RGBColor(96, 165, 250)

        # Title
        title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.75), Inches(11.7), Inches(0.8))
        tf_title = title_box.text_frame
        tf_title.word_wrap = True
        p_title = tf_title.paragraphs[0]
        p_title.text = title_text
        p_title.font.size = Pt(24)
        p_title.font.bold = True
        p_title.font.color.rgb = TEXT_DARK if not dark_mode else WHITE

        # Footer
        footer_box = slide.shapes.add_textbox(Inches(0.8), Inches(7.0), Inches(11.7), Inches(0.3))
        tf_foot = footer_box.text_frame
        p_foot = tf_foot.paragraphs[0]
        p_foot.text = "HostelFix • Smart Hostel Facility & Complaint Management System"
        p_foot.font.size = Pt(9)
        p_foot.font.color.rgb = TEXT_MUTED if not dark_mode else TEXT_LIGHT_MUTED

    def create_card(slide, left, top, width, height, bg_color=CARD_BG, border_color=CARD_BORDER):
        card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
        card.fill.solid()
        card.fill.fore_color.rgb = bg_color
        if border_color:
            card.line.color.rgb = border_color
            card.line.width = Pt(1.5)
        else:
            card.line.fill.background()
        return card

    col_w = Inches(3.65)
    gap = Inches(0.35)

    # =========================================================================
    # SLIDE 1: TITLE SLIDE (Dark Mode)
    # =========================================================================
    s1 = prs.slides.add_slide(blank_layout)
    add_bg_color(s1, DARK_BG)

    # Accent decorative bar
    bar = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(1.2), Inches(0.1), Inches(4.8))
    bar.fill.solid()
    bar.fill.fore_color.rgb = PRIMARY_BLUE
    bar.line.fill.background()

    # Title Container
    t_box = s1.shapes.add_textbox(Inches(1.2), Inches(1.2), Inches(11.0), Inches(4.8))
    tf1 = t_box.text_frame
    tf1.word_wrap = True

    p = tf1.paragraphs[0]
    p.text = "CSE226 CAPSTONE PROJECT • ANDROID & CLOUD COMPUTING"
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = RGBColor(96, 165, 250)
    p.space_after = Pt(12)

    p = tf1.add_paragraph()
    p.text = "HostelFix"
    p.font.size = Pt(50)
    p.font.bold = True
    p.font.color.rgb = WHITE
    p.space_after = Pt(8)

    p = tf1.add_paragraph()
    p.text = "Smart Hostel Facility & Grievance Management System"
    p.font.size = Pt(22)
    p.font.color.rgb = RGBColor(226, 232, 240)
    p.space_after = Pt(24)

    p = tf1.add_paragraph()
    p.text = "An intelligent, multi-role campus management platform powered by Kotlin Jetpack Compose,\nCloud Firestore serverless infrastructure, and Google Gemini 1.5 AI triage."
    p.font.size = Pt(14)
    p.font.color.rgb = TEXT_LIGHT_MUTED
    p.space_after = Pt(36)

    p = tf1.add_paragraph()
    p.text = "Key Pillars:  ⚡ Modern Compose UI   •   ☁️ Real-time Firebase Sync   •   🤖 Google Gemini AI Triage   •   🛡️ Role-Based Access"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = RGBColor(56, 189, 248)

    # =========================================================================
    # SLIDE 2: PROBLEM STATEMENT & MOTIVATION
    # =========================================================================
    s2 = prs.slides.add_slide(blank_layout)
    add_bg_color(s2, LIGHT_BG)
    add_header(s2, "Background & Motivation", "The Challenge in Conventional Hostel Management")

    # Card 1: Legacy Paper Systems
    create_card(s2, Inches(0.8), Inches(1.7), Inches(5.6), Inches(4.9), WHITE, RGBColor(254, 202, 202))
    tb1 = s2.shapes.add_textbox(Inches(1.1), Inches(1.9), Inches(5.0), Inches(4.5))
    tf1 = tb1.text_frame
    tf1.word_wrap = True

    p = tf1.paragraphs[0]
    p.text = "❌ Conventional Paper-Register System"
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = RGBColor(220, 38, 38)
    p.space_after = Pt(16)

    points1 = [
        ("Physical Logbooks", "Complaints recorded in physical registers at warden gates; easily misplaced, damaged, or untracked."),
        ("Zero Visibility", "Students have no tracking mechanism after registering an issue; no updates on progress."),
        ("Slow Resolution", "Takes an average of 4–7 days for simple maintenance issues (plumbing, electrical, Wi-Fi)."),
        ("Lack of Accountability", "No record of which staff member was assigned or when the issue was actually fixed."),
        ("No Analytics", "Campus authorities cannot identify recurring hostel infrastructure bottlenecks.")
    ]
    for title, desc in points1:
        p = tf1.add_paragraph()
        p.text = f"• {title}: "
        p.font.bold = True
        p.font.size = Pt(12)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(10)

    # Card 2: The HostelFix Solution
    create_card(s2, Inches(6.8), Inches(1.7), Inches(5.7), Inches(4.9), WHITE, RGBColor(187, 247, 208))
    tb2 = s2.shapes.add_textbox(Inches(7.1), Inches(1.9), Inches(5.1), Inches(4.5))
    tf2 = tb2.text_frame
    tf2.word_wrap = True

    p = tf2.paragraphs[0]
    p.text = "✅ The HostelFix Smart Solution"
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = RGBColor(22, 163, 74)
    p.space_after = Pt(16)

    points2 = [
        ("Instant Digital Reporting", "Residents lodge grievances with category, priority, and location details in under 30 seconds."),
        ("Real-time Timeline Tracking", "Live status transitions: Submitted ➔ Assigned ➔ In Progress ➔ Resolved."),
        ("AI-Powered Triage", "Google Gemini AI auto-classifies category, predicts priority, and refines issue briefs."),
        ("Role-Scoped Dashboards", "Tailored portals for Students, Wardens (per hostel block), and Central Administrators."),
        ("Closed-Loop Feedback", "Mandatory star rating and feedback ensures student satisfaction before ticket closure.")
    ]
    for title, desc in points2:
        p = tf2.add_paragraph()
        p.text = f"• {title}: "
        p.font.bold = True
        p.font.size = Pt(12)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(10)

    # =========================================================================
    # SLIDE 3: SYSTEM ARCHITECTURE & TECH STACK
    # =========================================================================
    s3 = prs.slides.add_slide(blank_layout)
    add_bg_color(s3, LIGHT_BG)
    add_header(s3, "Engineering Architecture", "Modern Native Android & Serverless Cloud Stack")

    pillars = [
        ("📱 Native Android Frontend", PRIMARY_BLUE, [
            ("Language", "Kotlin 1.9+ (Modern, expressive, memory-safe)"),
            ("UI Framework", "Jetpack Compose (100% declarative UI toolkit)"),
            ("Design System", "Material 3 (Dynamic Color, Dark/Light modes)"),
            ("Architecture", "MVVM + Clean Architecture (Data, Domain, Presentation)"),
            ("State Management", "Kotlin Coroutines, StateFlow, ViewModel")
        ]),
        ("☁️ Serverless Cloud Backend", TEAL_ACCENT, [
            ("Authentication", "Firebase Auth (Institutional email & password)"),
            ("Database", "Cloud Firestore (Real-time NoSQL document store)"),
            ("Reactive Sync", "Firestore Snapshot Listeners (sub-second sync)"),
            ("Access Control", "Granular RBAC security rules at document path level"),
            ("Serverless Edge", "Zero server maintenance costs on Google Cloud infrastructure")
        ]),
        ("🤖 AI & System Services", AMBER_ACCENT, [
            ("AI Diagnostics", "Google Gemini 1.5 Flash (Generative AI triage)"),
            ("Push Notifications", "Firebase Cloud Messaging (FCM) & heads-up alerts"),
            ("Sync Engine", "Custom NotificationSyncManager (real-time cross-device)"),
            ("Provisioning", "Python REST Bulk Ingestion Tool (Zero manual entry)"),
            ("Permissions", "Android 13+ POST_NOTIFICATIONS runtime permissions")
        ])
    ]

    for i, (p_title, p_color, items) in enumerate(pillars):
        left = Inches(0.8) + i * (col_w + gap)
        create_card(s3, left, Inches(1.7), col_w, Inches(4.9), WHITE, p_color)
        tb = s3.shapes.add_textbox(left + Inches(0.25), Inches(1.9), col_w - Inches(0.5), Inches(4.5))
        tf = tb.text_frame
        tf.word_wrap = True

        p = tf.paragraphs[0]
        p.text = p_title
        p.font.size = Pt(16)
        p.font.bold = True
        p.font.color.rgb = p_color
        p.space_after = Pt(14)

        for label, val in items:
            p = tf.add_paragraph()
            p.text = f"{label}\n"
            p.font.bold = True
            p.font.size = Pt(11)
            p.font.color.rgb = TEXT_DARK
            run = p.add_run()
            run.text = val
            run.font.bold = False
            run.font.size = Pt(11)
            run.font.color.rgb = TEXT_MUTED
            p.space_after = Pt(10)

    # =========================================================================
    # SLIDE 4: ROLE-BASED ACCESS CONTROL (RBAC)
    # =========================================================================
    s4 = prs.slides.add_slide(blank_layout)
    add_bg_color(s4, LIGHT_BG)
    add_header(s4, "Access Control & Governance", "Role-Based Access for Campus Stakeholders")

    roles = [
        ("🎓 Student / Resident Portal", PRIMARY_BLUE, [
            "Institutional Login: Secure credential authentication; self-registration removed for enterprise security.",
            "Smart Submission: Log issues with category, priority, description, and room location.",
            "AI Assistant: One-tap Gemini triage for enhanced descriptions and auto-categorization.",
            "Live Tracking: Real-time progress bar from Submitted to Resolved.",
            "Feedback Rating: 1 to 5 star rating and comments upon issue resolution."
        ]),
        ("🏢 Hostel Warden Portal", TEAL_ACCENT, [
            "Block Scoping: Filtered strictly to the warden's assigned hostel (e.g. Boys Hostel BH5).",
            "Urgency Alerts: High-priority banner highlights urgent electrical/water emergencies.",
            "Staff Assignment: Delegate complaints to specialized staff (Electrician, Plumber, Carpenter).",
            "Status Updating: Transition ticket lifecycle to In Progress and Resolved.",
            "Direct Review: View grievance details, resident contact details, and room numbers."
        ]),
        ("🏛️ Central Admin Portal", RGBColor(124, 58, 237), [
            "Macro Oversight: Campus-wide visibility across all hostel buildings and resident blocks.",
            "Department Routing: Allocate centralized maintenance departments and supervise staff workload.",
            "Metric Analytics: Track total volume, pending grievances, and resolved cases.",
            "Quality Auditing: Review student feedback, star ratings, and staff turnaround performance.",
            "Roster Ingestion: Bulk import hundreds of residents in seconds via institutional CSV tool."
        ])
    ]

    for i, (r_title, r_color, items) in enumerate(roles):
        left = Inches(0.8) + i * (col_w + gap)
        create_card(s4, left, Inches(1.7), col_w, Inches(4.9), WHITE, r_color)
        tb = s4.shapes.add_textbox(left + Inches(0.25), Inches(1.9), col_w - Inches(0.5), Inches(4.5))
        tf = tb.text_frame
        tf.word_wrap = True

        p = tf.paragraphs[0]
        p.text = r_title
        p.font.size = Pt(15)
        p.font.bold = True
        p.font.color.rgb = r_color
        p.space_after = Pt(14)

        for item in items:
            p = tf.add_paragraph()
            parts = item.split(": ", 1)
            p.text = f"• {parts[0]}: "
            p.font.bold = True
            p.font.size = Pt(11)
            p.font.color.rgb = TEXT_DARK
            if len(parts) > 1:
                run = p.add_run()
                run.text = parts[1]
                run.font.bold = False
                run.font.color.rgb = TEXT_MUTED
            p.space_after = Pt(10)

    # =========================================================================
    # SLIDE 5: KEY FEATURE 1 - COMPLAINT SUBMISSION & TRACKING
    # =========================================================================
    s5 = prs.slides.add_slide(blank_layout)
    add_bg_color(s5, LIGHT_BG)
    add_header(s5, "Core Functionality", "Intelligent Grievance Submission & Live Tracking")

    # Left Card: Submission
    create_card(s5, Inches(0.8), Inches(1.7), Inches(5.6), Inches(4.9), WHITE)
    tb_l = s5.shapes.add_textbox(Inches(1.1), Inches(1.9), Inches(5.0), Inches(4.5))
    tf_l = tb_l.text_frame
    tf_l.word_wrap = True

    p = tf_l.paragraphs[0]
    p.text = "📝 Frictionless Grievance Submission"
    p.font.size = Pt(17)
    p.font.bold = True
    p.font.color.rgb = PRIMARY_BLUE
    p.space_after = Pt(14)

    sub_items = [
        ("Unique Tracking ID", "System automatically synthesizes tracking tokens formatted as HF-YYYYMMDD-XXXX (e.g., HF-20261117-4821)."),
        ("Pre-filled Identity", "Student hostel name, block, and room number are automatically injected from their verified institutional record."),
        ("Multi-Category Classification", "Supports 8 distinct maintenance categories: Electricity, Plumbing, Water Supply, Internet/Wi-Fi, Cleaning, Furniture, Room Maintenance, and Other."),
        ("Priority Declaration", "Residents declare urgency (Low, Medium, High, Emergency) to assist first-response teams."),
        ("Dynamic Form Validation", "Real-time field checks ensure complete details (title, category, room, description) before submission.")
    ]
    for label, desc in sub_items:
        p = tf_l.add_paragraph()
        p.text = f"• {label}: "
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(9)

    # Right Card: Lifecycle Tracking
    create_card(s5, Inches(6.8), Inches(1.7), Inches(5.7), Inches(4.9), WHITE)
    tb_r = s5.shapes.add_textbox(Inches(7.1), Inches(1.9), Inches(5.1), Inches(4.5))
    tf_r = tb_r.text_frame
    tf_r.word_wrap = True

    p = tf_r.paragraphs[0]
    p.text = "🔄 Live 4-Stage Resolution Stepper"
    p.font.size = Pt(17)
    p.font.bold = True
    p.font.color.rgb = TEAL_ACCENT
    p.space_after = Pt(14)

    stages = [
        ("Stage 1: Submitted", "Grievance recorded in database. Warden and Central Admin are instantly alerted via real-time push."),
        ("Stage 2: Assigned", "Hostel Warden or Central Admin allocates specialized department (e.g., Electrical) and named technician."),
        ("Stage 3: In Progress", "Ground staff arrives at the resident's room and commences repair; student notified."),
        ("Stage 4: Resolved", "Work verified and marked complete. Complaint shifts to satisfaction review mode for student rating."),
        ("Audit Logs", "Every status transition logs exact timestamps, department tags, and staff identity for administrative auditing.")
    ]
    for label, desc in stages:
        p = tf_r.add_paragraph()
        p.text = f"• {label}: "
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(9)

    # =========================================================================
    # SLIDE 6: KEY FEATURE 2 - GOOGLE GEMINI AI TRIAGE
    # =========================================================================
    s6 = prs.slides.add_slide(blank_layout)
    add_bg_color(s6, LIGHT_BG)
    add_header(s6, "Artificial Intelligence Integration", "Google Gemini 1.5 Flash AI Triage & Assistant")

    # Banner Card across top
    create_card(s6, Inches(0.8), Inches(1.6), Inches(11.7), Inches(1.3), RGBColor(238, 242, 255), PRIMARY_BLUE)
    tb_b = s6.shapes.add_textbox(Inches(1.0), Inches(1.7), Inches(11.3), Inches(1.1))
    tf_b = tb_b.text_frame
    tf_b.word_wrap = True
    p = tf_b.paragraphs[0]
    p.text = "⚡ Built-in Generative AI Assistant: Analyzing Grievances at the Edge"
    p.font.size = Pt(15)
    p.font.bold = True
    p.font.color.rgb = PRIMARY_BLUE
    p.space_after = Pt(4)
    p = tf_b.add_paragraph()
    p.text = "HostelFix integrates Google Gemini 1.5 Flash via generative AI SDK to automatically triage resident grievances, assess severity, suggest departments, and convert vague notes into professional maintenance work orders."
    p.font.size = Pt(11)
    p.font.color.rgb = TEXT_DARK

    # 3 Capabilities Cards
    ai_cards = [
        ("🔍 Automated Triage & Priority", [
            ("Category Prediction", "Maps informal text (e.g. 'sparks from switchboard') to formal category (Electricity)."),
            ("Urgency Assessment", "Classifies risk into Low, Medium, High, or Critical based on safety impact."),
            ("Department Tagging", "Directly targets the relevant campus division (e.g., General Maintenance).")
        ]),
        ("✍️ Description Enhancement", [
            ("Professional Formats", "Converts casual complaints ('fan slow and noisy') into technical specifications."),
            ("Equipment Diagnostics", "Includes location context, observed symptom, and suggested equipment parts."),
            ("Actionable Work Orders", "Saves technician diagnosis time by identifying problem scope upfront.")
        ]),
        ("⚡ 1-Tap UI Replacement", [
            ("'Replace Sections'", "Updates Category, Department, and Priority dropdowns instantly with AI recommendations."),
            ("'Better Description'", "Replaces student description box with the upgraded AI professional maintenance text."),
            ("'Apply All'", "Applies both triage metadata and upgraded text with a single tap.")
        ])
    ]

    for i, (title, items) in enumerate(ai_cards):
        left = Inches(0.8) + i * (col_w + gap)
        create_card(s6, left, Inches(3.1), col_w, Inches(3.5), WHITE)
        tb = s6.shapes.add_textbox(left + Inches(0.2), Inches(3.25), col_w - Inches(0.4), Inches(3.2))
        tf = tb.text_frame
        tf.word_wrap = True

        p = tf.paragraphs[0]
        p.text = title
        p.font.size = Pt(14)
        p.font.bold = True
        p.font.color.rgb = PRIMARY_BLUE
        p.space_after = Pt(10)

        for h, d in items:
            p = tf.add_paragraph()
            p.text = f"• {h}: "
            p.font.bold = True
            p.font.size = Pt(10.5)
            p.font.color.rgb = TEXT_DARK
            run = p.add_run()
            run.text = d
            run.font.bold = False
            run.font.color.rgb = TEXT_MUTED
            p.space_after = Pt(7)

    # =========================================================================
    # SLIDE 7: KEY FEATURE 3 - REAL-TIME NOTIFICATION ENGINE
    # =========================================================================
    s7 = prs.slides.add_slide(blank_layout)
    add_bg_color(s7, LIGHT_BG)
    add_header(s7, "Real-Time Communication", "Targeted Cross-Device Notification Engine")

    # Left: The Architecture
    create_card(s7, Inches(0.8), Inches(1.7), Inches(5.6), Inches(4.9), WHITE)
    tb_nl = s7.shapes.add_textbox(Inches(1.0), Inches(1.9), Inches(5.2), Inches(4.5))
    tf_nl = tb_nl.text_frame
    tf_nl.word_wrap = True

    p = tf_nl.paragraphs[0]
    p.text = "📡 The Cross-Device Sync Architecture"
    p.font.size = Pt(17)
    p.font.bold = True
    p.font.color.rgb = PRIMARY_BLUE
    p.space_after = Pt(14)

    notif_tech = [
        ("The Challenge", "Traditional local notifications alert the sender's own phone (e.g., student sees notification for their own action while staff sees nothing)."),
        ("NotificationSyncManager", "Engineered a reactive background manager using Cloud Firestore Snapshot Listeners that listens to notifications where userId == currentUser.uid."),
        ("Zero-Cost Push", "Operates entirely on Firebase free Spark tier with sub-second real-time latency across physical smartphones without requiring paid Cloud Functions."),
        ("No Self-Alert Spams", "Intelligently suppresses self-notifications; the person initiating the action is never buzzed for their own changes."),
        ("Deep Linking", "Tapping the status bar notification launches MainActivity and routes directly into the complaint's detail screen.")
    ]
    for label, desc in notif_tech:
        p = tf_nl.add_paragraph()
        p.text = f"• {label}: "
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(9)

    # Right: The Two Flow Models
    create_card(s7, Inches(6.8), Inches(1.7), Inches(5.7), Inches(4.9), WHITE)
    tb_nr = s7.shapes.add_textbox(Inches(7.1), Inches(1.9), Inches(5.1), Inches(4.5))
    tf_nr = tb_nr.text_frame
    tf_nr.word_wrap = True

    p = tf_nr.paragraphs[0]
    p.text = "🔔 Directed Dual-Flow Alert System"
    p.font.size = Pt(17)
    p.font.bold = True
    p.font.color.rgb = TEAL_ACCENT
    p.space_after = Pt(14)

    p = tf_nr.add_paragraph()
    p.text = "Flow 1: Student Raises Grievance"
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = PRIMARY_BLUE
    p.space_after = Pt(4)

    flow1 = [
        ("Student Phone", "Silent. Only an in-app history log is saved."),
        ("Warden Phone", "Rings immediately with heads-up notification: '[BH5 - Room 102] Water Leakage (Plumbing)'."),
        ("Admin Phone", "Central notification triggered for administrative monitoring.")
    ]
    for role, act in flow1:
        p = tf_nr.add_paragraph()
        p.text = f"   ➔ {role}: "
        p.font.bold = True
        p.font.size = Pt(10.5)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = act
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(4)

    p = tf_nr.add_paragraph()
    p.text = "\nFlow 2: Warden/Admin Updates Status or Assigns Staff"
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = TEAL_ACCENT
    p.space_after = Pt(4)

    flow2 = [
        ("Warden/Admin Phone", "Silent. No self-alert for the person performing the update."),
        ("Student Phone", "Immediately buzzes: 'Warden Updated Status: Complaint #HF-20261117-4821 is now In Progress'.")
    ]
    for role, act in flow2:
        p = tf_nr.add_paragraph()
        p.text = f"   ➔ {role}: "
        p.font.bold = True
        p.font.size = Pt(10.5)
        p.font.color.rgb = TEXT_DARK
        run = p.add_run()
        run.text = act
        run.font.bold = False
        run.font.color.rgb = TEXT_MUTED
        p.space_after = Pt(4)

    # =========================================================================
    # SLIDE 8: KEY FEATURE 4 - FEEDBACK, ANALYTICS & DASHBOARD
    # =========================================================================
    s8 = prs.slides.add_slide(blank_layout)
    add_bg_color(s8, LIGHT_BG)
    add_header(s8, "Auditing & Accountability", "Feedback Loop, Analytics & Dashboard Insights")

    cards_s8 = [
        ("⭐ Closed-Loop Feedback", PRIMARY_BLUE, [
            ("Interactive Star Rating", "Residents provide 1 to 5 star ratings upon grievance resolution."),
            ("Qualitative Comments", "Students submit feedback notes on repair quality and technician behavior."),
            ("Preventing Premature Closure", "Ensures wardens cannot mark complaints resolved without resident sign-off."),
            ("Administrative Visibility", "All feedback is audited in real-time from the Central Admin Portal.")
        ]),
        ("🚨 High-Priority Emergency Banners", RGBColor(220, 38, 38), [
            ("Critical Issue Highlighting", "Automatic red warning cards surfaced at the top of Warden and Admin dashboards."),
            ("Fast-Track Emergencies", "Electrical hazards, severe water leaks, and security issues prioritized first."),
            ("Pending Age Tracking", "Visual indicators for tickets approaching or exceeding standard service hours."),
            ("Zero Lost Issues", "Guarantees high-risk hostel grievances never get lost in ticket backlogs.")
        ]),
        ("📊 Real-Time Metrics & Filtering", TEAL_ACCENT, [
            ("Live Counter Cards", "Displays Total Complaints, In Progress Count, and Resolved Tickets in real time."),
            ("Multi-Filter Chips", "Filter grievances on-the-fly by Category, Priority, or Resolution Status."),
            ("Instant Search Bar", "Fast text search querying by Complaint ID, Room Number, or Title."),
            ("Memory-Sorted Data", "In-memory descending sort eliminates Firestore composite index requirements.")
        ])
    ]

    for i, (title, color, items) in enumerate(cards_s8):
        left = Inches(0.8) + i * (col_w + gap)
        create_card(s8, left, Inches(1.7), col_w, Inches(4.9), WHITE, color)
        tb = s8.shapes.add_textbox(left + Inches(0.2), Inches(1.9), col_w - Inches(0.4), Inches(4.5))
        tf = tb.text_frame
        tf.word_wrap = True

        p = tf.paragraphs[0]
        p.text = title
        p.font.size = Pt(15)
        p.font.bold = True
        p.font.color.rgb = color
        p.space_after = Pt(14)

        for h, d in items:
            p = tf.add_paragraph()
            p.text = f"• {h}: "
            p.font.bold = True
            p.font.size = Pt(11)
            p.font.color.rgb = TEXT_DARK
            run = p.add_run()
            run.text = d
            run.font.bold = False
            run.font.color.rgb = TEXT_MUTED
            p.space_after = Pt(10)

    # =========================================================================
    # SLIDE 9: SECURITY, ENTERPRISE PROVISIONING & DATA INTEGRITY
    # =========================================================================
    s9 = prs.slides.add_slide(blank_layout)
    add_bg_color(s9, LIGHT_BG)
    add_header(s9, "Governance & Security", "Enterprise Security & Automated Bulk Ingestion")

    cards_s9 = [
        ("🔐 Institutional Access Model", PRIMARY_BLUE, [
            ("No Self-Registration", "Create Account prompt intentionally removed from Login. Only authorized campus users can access."),
            ("Role-Specific Authentication", "Residents log in under dedicated tabs (Student, Warden, Admin) with role validation."),
            ("Session Persistence", "Firebase Authentication keeps users signed in with automatic token renewal."),
            ("Institutional Safeguard", "Prevents unauthorized external users from filing spam grievances on campus infrastructure.")
        ]),
        ("⚡ Automated Bulk User Ingestion", TEAL_ACCENT, [
            ("Zero Manual Data Entry", "Includes custom Python onboarding tool (import_users.py) utilizing standard libraries."),
            ("CSV Roster Ingestion", "Reads institutional roster CSV (Name, Email, Hostel, Block, Room, Phone, Role)."),
            ("Dual Sync", "Simultaneously creates Firebase Auth accounts and initializes Cloud Firestore profiles."),
            ("Blazing Fast", "Onboards over 100 residents and staff in under 10 seconds into the cloud database.")
        ]),
        ("🛡️ Granular Firestore Rules", RGBColor(124, 58, 237), [
            ("Document-Level Isolation", "Strict security rules restrict students to their own records and complaints."),
            ("Warden Block Boundary", "Hostel wardens can only view and update complaints belonging to their assigned hostel."),
            ("Read-Only Official Profiles", "Profile fields (hostel, room, name) are strictly read-only for residents to prevent falsification."),
            ("Public Staff Directory", "departments/staff_directory allows cross-role notification dispatch without security friction.")
        ])
    ]

    for i, (title, color, items) in enumerate(cards_s9):
        left = Inches(0.8) + i * (col_w + gap)
        create_card(s9, left, Inches(1.7), col_w, Inches(4.9), WHITE, color)
        tb = s9.shapes.add_textbox(left + Inches(0.2), Inches(1.9), col_w - Inches(0.4), Inches(4.5))
        tf = tb.text_frame
        tf.word_wrap = True

        p = tf.paragraphs[0]
        p.text = title
        p.font.size = Pt(15)
        p.font.bold = True
        p.font.color.rgb = color
        p.space_after = Pt(14)

        for h, d in items:
            p = tf.add_paragraph()
            p.text = f"• {h}: "
            p.font.bold = True
            p.font.size = Pt(11)
            p.font.color.rgb = TEXT_DARK
            run = p.add_run()
            run.text = d
            run.font.bold = False
            run.font.color.rgb = TEXT_MUTED
            p.space_after = Pt(10)

    # =========================================================================
    # SLIDE 10: PROJECT DELIVERABLES & KEY TAKEAWAYS (Dark Mode - Future Scope Removed)
    # =========================================================================
    s10 = prs.slides.add_slide(blank_layout)
    add_bg_color(s10, DARK_BG)
    add_header(s10, "Summary & Key Deliverables", "System Verification, Deliverables & Engineering Takeaways", dark_mode=True)

    # Card 1: Key Achievements & Deliverables
    create_card(s10, Inches(0.8), Inches(1.7), Inches(5.6), Inches(4.9), DARK_CARD, RGBColor(51, 65, 85))
    tb_res = s10.shapes.add_textbox(Inches(1.1), Inches(1.9), Inches(5.0), Inches(4.5))
    tf_res = tb_res.text_frame
    tf_res.word_wrap = True

    p = tf_res.paragraphs[0]
    p.text = "🎯 Core Deliverables Achieved"
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = RGBColor(96, 165, 250)
    p.space_after = Pt(14)

    achievements = [
        ("100% Digital Shift", "Eliminated physical paper registers across campus hostel gates completely."),
        ("Sub-Second Synchronization", "Real-time updates delivered across student, warden, and admin devices instantly."),
        ("80% Faster Triage", "Google Gemini AI automates classification, urgency tagging, and technical description writing."),
        ("Complete Transparency", "Full visibility for students into who is fixing their room issue and when."),
        ("Institutional Scalability", "Serverless cloud architecture easily scales from 1 hostel to a university campus.")
    ]
    for label, desc in achievements:
        p = tf_res.add_paragraph()
        p.text = f"• {label}: "
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = WHITE
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_LIGHT_MUTED
        p.space_after = Pt(10)

    # Card 2: Engineering Highlights & Key Learnings
    create_card(s10, Inches(6.8), Inches(1.7), Inches(5.7), Inches(4.9), DARK_CARD, RGBColor(51, 65, 85))
    tb_fut = s10.shapes.add_textbox(Inches(7.1), Inches(1.9), Inches(5.1), Inches(4.5))
    tf_fut = tb_fut.text_frame
    tf_fut.word_wrap = True

    p = tf_fut.paragraphs[0]
    p.text = "💡 Engineering Highlights"
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = RGBColor(52, 211, 153)
    p.space_after = Pt(14)

    learnings = [
        ("Clean Architecture", "Strict separation of concerns across Data, Domain, and Presentation layers for maintainability."),
        ("Resilient Fallbacks", "Multi-tier admin/warden discovery ensuring notifications deliver regardless of Firestore rules."),
        ("100% Declarative UI", "Built entirely in Jetpack Compose with Material 3 dynamic color and dark/light mode support."),
        ("Zero-Cost Infrastructure", "Serverless setup operates entirely on Firebase free Spark tier with sub-second performance."),
        ("Enterprise Provisioning", "Institutional CSV onboarding tool ensures zero manual data entry and strict identity security.")
    ]
    for label, desc in learnings:
        p = tf_fut.add_paragraph()
        p.text = f"• {label}: "
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = WHITE
        run = p.add_run()
        run.text = desc
        run.font.bold = False
        run.font.color.rgb = TEXT_LIGHT_MUTED
        p.space_after = Pt(10)

    prs.save(output_path)
    print(f"Updated presentation saved successfully to: {os.path.abspath(output_path)}")

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "HostelFix_Project_Presentation.pptx"
    create_deck(out)
