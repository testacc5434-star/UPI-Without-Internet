"""Generate Payplus college project presentation — 10 slides."""
import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.enum.shapes import MSO_SHAPE
from PIL import Image, ImageDraw, ImageFont

OUTPUT = r"C:\Users\dasmi\OneDrive\college project\UPI_Without_Internet-main\docs\Payplus_Offline_Digital_Payments_Presentation.pptx"
ASSETS = r"C:\Users\dasmi\OneDrive\college project\UPI_Without_Internet-main\docs\ppt_assets"
os.makedirs(ASSETS, exist_ok=True)

PROJECT = "Payplus"
SUBTITLE = "Offline Digital Payments"
TEAM = ["Dasmita Gowari", "Atharva Patil", "Amit Ghule"]
DEPT = "Department of Computer Engineering"
FONT_TITLE = "Calibri"
FONT_BODY = "Calibri"

# Academic-friendly palette
BG = RGBColor(0xF4, 0xF7, 0xFB)
BG_DARK = RGBColor(0x1E, 0x3A, 0x5F)
CARD = RGBColor(0xFF, 0xFF, 0xFF)
PRIMARY = RGBColor(0x1E, 0x6F, 0xB9)
SECONDARY = RGBColor(0x0E, 0x9F, 0x8E)
ACCENT = RGBColor(0xF5, 0x9E, 0x0B)
TEXT = RGBColor(0x1E, 0x29, 0x3B)
TEXT_LIGHT = RGBColor(0x64, 0x74, 0x8B)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
GREEN = RGBColor(0x05, 0x96, 0x69)
RED = RGBColor(0xDC, 0x26, 0x26)

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
BLANK = prs.slide_layouts[6]


def bg(slide, color=BG):
    slide.background.fill.solid()
    slide.background.fill.fore_color.rgb = color


def rect(slide, l, t, w, h, fill, line=None, rounded=True):
    sh = slide.shapes.add_shape(
        MSO_SHAPE.ROUNDED_RECTANGLE if rounded else MSO_SHAPE.RECTANGLE, l, t, w, h)
    sh.fill.solid()
    sh.fill.fore_color.rgb = fill
    if line:
        sh.line.color.rgb = line
        sh.line.width = Pt(1.2)
    else:
        sh.line.fill.background()
    return sh


def txt(slide, l, t, w, h, text, size=18, color=TEXT, bold=False, align=PP_ALIGN.LEFT, font=FONT_BODY):
    box = slide.shapes.add_textbox(l, t, w, h)
    tf = box.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = text
    p.font.size = Pt(size)
    p.font.bold = bold
    p.font.name = font
    p.font.color.rgb = color
    p.alignment = align
    return box


def bullets(slide, l, t, w, h, items, size=16, color=TEXT, bold_first=False):
    box = slide.shapes.add_textbox(l, t, w, h)
    tf = box.text_frame
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = item
        p.font.size = Pt(size)
        p.font.name = FONT_BODY
        p.font.color.rgb = color
        p.font.bold = bold_first and i == 0
        p.space_after = Pt(10)
        p.level = 0
    return box


def header_bar(slide, title, slide_no):
    rect(slide, Inches(0), Inches(0), Inches(13.333), Inches(1.15), BG_DARK)
    rect(slide, Inches(0), Inches(1.15), Inches(13.333), Inches(0.06), SECONDARY, rounded=False)
    txt(slide, Inches(0.55), Inches(0.28), Inches(9), Inches(0.55), title, 30, WHITE, True, font=FONT_TITLE)
    txt(slide, Inches(0.55), Inches(0.72), Inches(9), Inches(0.35), PROJECT + " — " + SUBTITLE, 13, RGBColor(0xBF, 0xDB, 0xFE))
    txt(slide, Inches(11.8), Inches(0.42), Inches(1.2), Inches(0.4), str(slide_no), 14, RGBColor(0x93, 0xC5, 0xFD), False, PP_ALIGN.RIGHT)


def footer(slide, text="Department of Computer Engineering"):
    txt(slide, Inches(0.55), Inches(7.05), Inches(12), Inches(0.3), text, 11, TEXT_LIGHT, False, PP_ALIGN.CENTER)


def get_fonts():
    try:
        return ImageFont.truetype("segoeui.ttf", 24), ImageFont.truetype("segoeui.ttf", 17), ImageFont.truetype("segoeuib.ttf", 28)
    except Exception:
        d = ImageFont.load_default()
        return d, d, d


def make_architecture():
    path = os.path.join(ASSETS, "payplus_arch.png")
    w, h = 1280, 560
    img = Image.new("RGB", (w, h), (244, 247, 251))
    draw = ImageDraw.Draw(img)
    f, fs, ft = get_fonts()
    draw.rounded_rectangle([20, 20, w - 20, h - 20], radius=20, fill=(255, 255, 255), outline=(30, 111, 185), width=3)
    draw.text((380, 35), "Payplus — System Architecture", fill=(30, 58, 95), font=ft)

    nodes = [
        (60, 160, 180, 100, "📱\nCustomer\nMobile App", (30, 111, 185)),
        (280, 160, 180, 100, "💳\nOffline\nWallet", (14, 159, 142)),
        (500, 160, 180, 100, "📡\nBluetooth\nMesh Relay", (245, 158, 11)),
        (720, 160, 180, 100, "🌐\nBridge\nNode (4G)", (5, 150, 105)),
        (940, 160, 180, 100, "🏦\nSpring Boot\nBackend", (220, 38, 38)),
        (500, 360, 180, 100, "🖥️\nAdmin /\nSupport Dashboard", (99, 102, 241)),
    ]
    for x, y, bw, bh, label, col in nodes:
        draw.rounded_rectangle([x, y, x + bw, y + bh], radius=14, fill=col)
        for i, line in enumerate(label.split("\n")):
            draw.text((x + 42, y + 18 + i * 26), line, fill=(255, 255, 255), font=fs)

    for x1, y1, x2, y2 in [(240, 210, 280, 210), (460, 210, 500, 210), (680, 210, 720, 210), (900, 210, 940, 210), (590, 260, 590, 360)]:
        draw.line([x1, y1, x2, y2], fill=(100, 116, 139), width=5)
        if x2 > x1:
            draw.polygon([(x2, y2), (x2 - 14, y2 - 9), (x2 - 14, y2 + 9)], fill=(100, 116, 139))
        elif y2 > y1:
            draw.polygon([(x2, y2), (x2 - 9, y2 - 14), (x2 + 9, y2 - 14)], fill=(100, 116, 139))

    draw.text((120, 490), "MySQL Database  •  Encrypted Settlement  •  Idempotent Processing", fill=(100, 116, 139), font=fs)
    img.save(path)
    return path


def make_demo_flow():
    path = os.path.join(ASSETS, "payplus_demo.png")
    w, h = 1280, 480
    img = Image.new("RGB", (w, h), (244, 247, 251))
    draw = ImageDraw.Draw(img)
    f, fs, ft = get_fonts()
    draw.rounded_rectangle([20, 20, w - 20, h - 20], radius=20, fill=(255, 255, 255), outline=(14, 159, 142), width=3)
    draw.text((430, 32), "Live Demo Flow", fill=(30, 58, 95), font=ft)

    steps = [
        ("1", "Select\nPayee", (30, 111, 185)),
        ("2", "Choose\nWallet / Mesh", (14, 159, 142)),
        ("3", "Encrypt\n& Send", (245, 158, 11)),
        ("4", "Gossip /\nInstant Pay", (5, 150, 105)),
        ("5", "Backend\nSettles", (220, 38, 38)),
    ]
    x = 80
    for num, label, col in steps:
        draw.rounded_rectangle([x, 120, x + 200, 280], radius=16, fill=col)
        draw.text((x + 88, 145), num, fill=(255, 255, 255), font=ft)
        for i, line in enumerate(label.split("\n")):
            draw.text((x + 40, 195 + i * 28), line, fill=(255, 255, 255), font=fs)
        if x < 880:
            draw.line([x + 205, 200, x + 245, 200], fill=(100, 116, 139), width=5)
            draw.polygon([(x + 245, 200), (x + 232, 192), (x + 232, 208)], fill=(100, 116, 139))
        x += 220

    draw.text((180, 340), "🟢 Mesh ON  →  Pay from Bank Account     |     🔴 Mesh OFF  →  Pay from Offline Wallet", fill=(30, 58, 95), font=fs)
    draw.text((280, 390), "Demo URL: http://localhost:8080", fill=(100, 116, 139), font=fs)
    img.save(path)
    return path


def make_cover_graphic():
    path = os.path.join(ASSETS, "payplus_cover.png")
    w, h = 500, 320
    img = Image.new("RGB", (w, h), (30, 58, 95))
    draw = ImageDraw.Draw(img)
    f, fs, ft = get_fonts()
    draw.rounded_rectangle([30, 30, w - 30, h - 30], radius=24, fill=(30, 111, 185))
    draw.text((130, 80), "Payplus", fill=(255, 255, 255), font=ft)
    draw.text((70, 140), "Offline Digital", fill=(191, 219, 254), font=f)
    draw.text((70, 175), "Payments", fill=(191, 219, 254), font=f)
    draw.text((120, 230), "💳  📡  🏦  📱", fill=(255, 255, 255), font=ft)
    img.save(path)
    return path


arch = make_architecture()
demo = make_demo_flow()
cover = make_cover_graphic()

# ================= SLIDE 1 — TITLE =================
s = prs.slides.add_slide(BLANK)
bg(s, BG_DARK)
rect(s, Inches(0), Inches(0), Inches(13.333), Inches(7.5), BG_DARK, rounded=False)
rect(s, Inches(0.6), Inches(0.55), Inches(12.1), Inches(6.4), RGBColor(0x25, 0x4F, 0x7A), PRIMARY, True)
s.shapes.add_picture(cover, Inches(8.2), Inches(1.5), width=Inches(4.2))

txt(s, Inches(0.9), Inches(1.4), Inches(7), Inches(0.5), "Project Title", 16, RGBColor(0xBF, 0xDB, 0xFE))
txt(s, Inches(0.9), Inches(1.95), Inches(7.2), Inches(1.1), "Payplus", 52, WHITE, True, font=FONT_TITLE)
txt(s, Inches(0.9), Inches(2.95), Inches(7.2), Inches(0.65), "Offline Digital Payments", 26, RGBColor(0xA7, 0xF3, 0xD0), False, font=FONT_TITLE)

txt(s, Inches(0.9), Inches(3.9), Inches(7), Inches(0.35), "Team Members", 15, RGBColor(0xBF, 0xDB, 0xFE), True)
for i, name in enumerate(TEAM):
    txt(s, Inches(0.9), Inches(4.3 + i * 0.42), Inches(7), Inches(0.38),
        f"{'①②③'[i]}  {name}", 18, WHITE)

txt(s, Inches(0.9), Inches(5.65), Inches(7.2), Inches(0.45), DEPT, 17, RGBColor(0x93, 0xC5, 0xFD), False)
txt(s, Inches(0.9), Inches(6.15), Inches(7.2), Inches(0.35), "Academic Project Presentation  •  2025–26", 13, RGBColor(0x94, 0xA3, 0xB8))
footer(s)

# ================= SLIDE 2 — PROBLEM STATEMENT =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Problem Statement", 2)

rect(s, Inches(0.55), Inches(1.55), Inches(6.0), Inches(5.2), CARD, PRIMARY, True)
txt(s, Inches(0.85), Inches(1.8), Inches(5.4), Inches(0.4), "🌍  Real-World Problem", 20, PRIMARY, True)
bullets(s, Inches(0.85), Inches(2.35), Inches(5.4), Inches(4.2), [
    "📵 UPI and digital payments need active internet",
    "🏘️ Villages and remote areas have poor / no network",
    "🏪 Shopkeepers cannot accept online payments offline",
    "💵 Customers fall back to cash — less digital adoption",
    "⏱️ Delayed or failed payments cause trust issues",
], 16)

rect(s, Inches(6.85), Inches(1.55), Inches(6.0), Inches(5.2), CARD, RED, True)
txt(s, Inches(7.15), Inches(1.8), Inches(5.4), Inches(0.4), "❓  Key Questions We Address", 20, RED, True)
bullets(s, Inches(7.15), Inches(2.35), Inches(5.4), Inches(4.2), [
    "How to pay digitally with zero internet?",
    "How to give instant confirmation to merchant?",
    "How to pay from bank account without pre-load?",
    "How to keep payments secure through relay devices?",
    "How to prevent double-charging and fraud?",
], 16)

txt(s, Inches(0.55), Inches(6.55), Inches(12.2), Inches(0.4),
    "Problem: Enable secure, reliable offline digital payments for rural and urban low-connectivity zones.",
    14, PRIMARY, True, PP_ALIGN.CENTER)
footer(s)

# ================= SLIDE 3 — OBJECTIVES =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Project Objectives", 3)

objs = [
    ("🎯", "Enable secure offline digital payments without continuous internet"),
    ("💳", "Provide instant wallet-based payments for villages and shops"),
    ("📡", "Support bank-account payments via encrypted Bluetooth mesh"),
    ("🟢", "Show mesh availability indicator to guide payment mode"),
    ("🔒", "Implement encryption, idempotency, and replay protection"),
    ("🖥️", "Build admin dashboard for monitoring and support"),
]
for i, (icon, line) in enumerate(objs):
    c, r = i % 2, i // 2
    x, y = Inches(0.55 + c * 6.45), Inches(1.55 + r * 1.72)
    rect(s, x, y, Inches(6.15), Inches(1.48), CARD, SECONDARY if i % 2 else PRIMARY, True)
    txt(s, x + Inches(0.2), y + Inches(0.28), Inches(0.55), Inches(0.55), icon, 26)
    txt(s, x + Inches(0.85), y + Inches(0.38), Inches(5.1), Inches(0.75), line, 15, TEXT)
footer(s)

# ================= SLIDE 4 — PROPOSED SOLUTION =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Proposed Solution", 4)

cards = [
    ("💳 Mode 1: Offline Wallet", PRIMARY, [
        "Pre-load wallet when internet is available",
        "Instant payment — no internet required",
        "Best for villages & local shops",
        "Immediate SUCCESS confirmation ✅",
        "Limit: ₹2,000 wallet / ₹500 per transaction",
    ], "🔴 Mesh OFF → Use Wallet"),
    ("📡 Mode 2: Mesh Payment", ACCENT, [
        "Pay directly from bank account",
        "Encrypted packet relays via Bluetooth",
        "Best for malls & crowded city areas",
        "Deferred settlement (10 min window) ⏳",
        "Requires 🟢 Mesh indicator ON",
    ], "🟢 Mesh ON → Bank Account"),
    ("📶 Smart Indicator", SECONDARY, [
        "Top-right corner on mobile app",
        "🟢 GREEN: 5+ nearby devices → mesh enabled",
        "🔴 RED: few devices → wallet only",
        "Prevents wrong payment mode",
        "Unique hybrid user guidance ⭐",
    ], "Context-Aware Selection"),
]
for i, (title, col, lines, tag) in enumerate(cards):
    x = Inches(0.55 + i * 4.25)
    rect(s, x, Inches(1.55), Inches(3.95), Inches(4.55), CARD, col, True)
    txt(s, x + Inches(0.2), Inches(1.75), Inches(3.55), Inches(0.45), title, 17, col, True)
    bullets(s, x + Inches(0.2), Inches(2.3), Inches(3.55), Inches(3.2), lines, 14)
    rect(s, x + Inches(0.25), Inches(5.55), Inches(3.45), Inches(0.42), RGBColor(0xF1, 0xF5, 0xF9))
    txt(s, x + Inches(0.25), Inches(5.6), Inches(3.45), Inches(0.35), tag, 12, col, True, PP_ALIGN.CENTER)

txt(s, Inches(0.55), Inches(6.35), Inches(12.2), Inches(0.4),
    "Hybrid Design: Wallet for instant rural payments  +  Mesh for bank-account payments in dense areas",
    13, TEXT, True, PP_ALIGN.CENTER)
footer(s)

# ================= SLIDE 5 — ARCHITECTURE =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "System Architecture", 5)
s.shapes.add_picture(arch, Inches(0.35), Inches(1.35), width=Inches(12.6))
txt(s, Inches(0.55), Inches(6.55), Inches(12.2), Inches(0.35),
    "Flow: Mobile App → Wallet / Mesh → Bridge Upload → Backend (Spring Boot + MySQL) → Admin Dashboard",
    13, TEXT_LIGHT, False, PP_ALIGN.CENTER)
footer(s)

# ================= SLIDE 6 — METHODOLOGY =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Methodology", 6)

steps = [
    ("Step 1", "📋 Requirements Analysis", "Studied offline payment gaps in rural & urban India; defined functional requirements"),
    ("Step 2", "🏗️ System Design", "Designed hybrid architecture: wallet + mesh + admin dashboard + security layer"),
    ("Step 3", "🔐 Security Design", "Hybrid RSA-OAEP + AES-256-GCM; SHA-256 idempotency; replay & tamper protection"),
    ("Step 4", "⚙️ Backend Development", "Built Spring Boot APIs, settlement pipeline, MySQL ledger integration"),
    ("Step 5", "📡 Mesh Simulation", "Implemented virtual device gossip to demonstrate Bluetooth relay"),
    ("Step 6", "🖥️ Dashboard & Testing", "Angular admin UI; unit & concurrency tests for idempotency"),
]
for i, (step, title, desc) in enumerate(steps):
    y = Inches(1.48 + i * 0.92)
    rect(s, Inches(0.55), y, Inches(12.2), Inches(0.78), CARD, PRIMARY if i % 2 == 0 else SECONDARY, True)
    txt(s, Inches(0.75), y + Inches(0.12), Inches(1.2), Inches(0.35), step, 11, TEXT_LIGHT, True)
    txt(s, Inches(1.95), y + Inches(0.1), Inches(3.8), Inches(0.4), title, 16, PRIMARY if i % 2 == 0 else SECONDARY, True)
    txt(s, Inches(5.85), y + Inches(0.15), Inches(6.6), Inches(0.5), desc, 14, TEXT)
footer(s)

# ================= SLIDE 7 — IMPLEMENTATION =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Implementation", 7)

rect(s, Inches(0.55), Inches(1.5), Inches(5.95), Inches(2.65), CARD, PRIMARY, True)
txt(s, Inches(0.8), Inches(1.68), Inches(5.5), Inches(0.4), "🛠️  Technology Stack", 19, PRIMARY, True)
bullets(s, Inches(0.8), Inches(2.15), Inches(5.5), Inches(1.9), [
    "☕ Java 21",
    "🍃 Spring Boot 3.3 (REST API + Security)",
    "🗄️ MySQL Database",
    "🅰️ Angular 19 — Admin Dashboard",
    "🔐 RSA + AES-GCM Hybrid Encryption",
    "📱 Android App (Planned Phase)",
], 15)

rect(s, Inches(0.55), Inches(4.35), Inches(5.95), Inches(2.45), CARD, SECONDARY, True)
txt(s, Inches(0.8), Inches(4.53), Inches(5.5), Inches(0.4), "📦  Key Modules", 19, SECONDARY, True)
bullets(s, Inches(0.8), Inches(5.0), Inches(5.5), Inches(1.65), [
    "HybridCryptoService — Encrypt / Decrypt",
    "MeshSimulatorService — Gossip Protocol",
    "IdempotencyService — Duplicate Prevention",
    "BridgeIngestionService — Settlement Pipeline",
    "SettlementService — Debit / Credit Ledger",
], 14)

rect(s, Inches(6.75), Inches(1.5), Inches(6.0), Inches(5.3), CARD, RGBColor(0x63, 0x66, 0xF1), True)
txt(s, Inches(7.0), Inches(1.68), Inches(5.5), Inches(0.4), "✅  What We Built", 19, RGBColor(0x63, 0x66, 0xF1), True)
bullets(s, Inches(7.0), Inches(2.15), Inches(5.5), Inches(4.4), [
    "Working backend with MySQL-ready design",
    "Admin dashboard with live demo controls",
    "Mesh gossip + bridge upload simulation",
    "Account balances & transaction ledger",
    "IdempotencyConcurrencyTest — 3 bridges, 1 settlement",
    "Tampered packet rejection (GCM tag verify)",
    "10-minute mesh settlement window",
    "Support for wallet + mesh dual mode",
], 14)
footer(s)

# ================= SLIDE 8 — LIVE DEMO =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Live Demo", 8)
s.shapes.add_picture(demo, Inches(0.35), Inches(1.3), width=Inches(12.6))

demo_steps = [
    ("1", "📤 Inject", "Create encrypted payment & inject into mesh"),
    ("2", "🔄 Gossip", "Packet hops across virtual devices"),
    ("3", "📡 Upload", "Bridge node uploads to backend"),
    ("4", "✅ Settle", "Balances update in MySQL ledger"),
]
for i, (n, title, desc) in enumerate(demo_steps):
    x = Inches(0.55 + i * 3.15)
    rect(s, x, Inches(4.75), Inches(2.95), Inches(1.95), CARD, PRIMARY, True)
    txt(s, x + Inches(0.15), Inches(4.88), Inches(0.4), Inches(0.35), n, 14, WHITE, True)
    rect(s, x + Inches(0.15), Inches(4.85), Inches(0.42), Inches(0.42), PRIMARY)
    txt(s, x + Inches(0.15), Inches(4.88), Inches(0.42), Inches(0.35), n, 14, WHITE, True, PP_ALIGN.CENTER)
    txt(s, x + Inches(0.65), Inches(4.9), Inches(2.1), Inches(0.35), title, 15, PRIMARY, True)
    txt(s, x + Inches(0.15), Inches(5.35), Inches(2.65), Inches(0.9), desc, 12, TEXT_LIGHT)

txt(s, Inches(0.55), Inches(6.75), Inches(12.2), Inches(0.35),
    "🌐  http://localhost:8080   |   Demo Accounts: alice@demo • bob@demo • carol@demo • dave@demo",
    12, SECONDARY, True, PP_ALIGN.CENTER)
footer(s)

# ================= SLIDE 9 — OUTCOMES =================
s = prs.slides.add_slide(BLANK)
bg(s)
header_bar(s, "Expected Outcomes & Results", 9)

outcomes = [
    ("✅", "Secure Offline Payments", "Encrypted data safe through untrusted relay devices"),
    ("✅", "Dual-Mode System", "Wallet for villages; mesh for bank payments in cities"),
    ("✅", "No Double Charging", "Idempotent backend — one settlement per payment"),
    ("✅", "Smart UX", "Green/red indicator guides correct payment mode"),
    ("✅", "Admin Operations", "Dashboard for monitoring, support & demo"),
    ("✅", "Tested & Verified", "Concurrency tests prove reliability under load"),
]
for i, (icon, title, desc) in enumerate(outcomes):
    c, r = i % 2, i // 2
    x, y = Inches(0.55 + c * 6.45), Inches(1.55 + r * 1.72)
    rect(s, x, y, Inches(6.15), Inches(1.48), CARD, GREEN, True)
    txt(s, x + Inches(0.15), y + Inches(0.22), Inches(0.5), Inches(0.5), icon, 22, GREEN)
    txt(s, x + Inches(0.7), y + Inches(0.18), Inches(5.2), Inches(0.35), title, 15, TEXT, True)
    txt(s, x + Inches(0.7), y + Inches(0.58), Inches(5.2), Inches(0.65), desc, 13, TEXT_LIGHT)

txt(s, Inches(0.55), Inches(6.55), Inches(12.2), Inches(0.35),
    "Future Scope: Android mobile app • Real Bluetooth mesh • NPCI / bank integration",
    12, PRIMARY, False, PP_ALIGN.CENTER)
footer(s)

# ================= SLIDE 10 — TEAM & THANK YOU =================
s = prs.slides.add_slide(BLANK)
bg(s, BG_DARK)
rect(s, Inches(0.55), Inches(0.65), Inches(12.2), Inches(6.2), RGBColor(0x25, 0x4F, 0x7A), PRIMARY, True)

txt(s, Inches(0.9), Inches(1.0), Inches(11.5), Inches(0.8), "Thank You!", 44, WHITE, True, PP_ALIGN.CENTER, FONT_TITLE)
txt(s, Inches(0.9), Inches(1.85), Inches(11.5), Inches(0.55), "Payplus — Offline Digital Payments", 24, RGBColor(0xA7, 0xF3, 0xD0), False, PP_ALIGN.CENTER, FONT_TITLE)

rect(s, Inches(3.2), Inches(2.65), Inches(6.9), Inches(3.35), RGBColor(0x1E, 0x3A, 0x5F), SECONDARY, True)
txt(s, Inches(3.5), Inches(2.85), Inches(6.3), Inches(0.4), "👥  Team Members", 20, WHITE, True, PP_ALIGN.CENTER)
for i, name in enumerate(TEAM):
    txt(s, Inches(3.5), Inches(3.4 + i * 0.55), Inches(6.3), Inches(0.45),
        f"{'①②③'[i]}  {name}", 20, WHITE, False, PP_ALIGN.CENTER)

txt(s, Inches(0.9), Inches(6.15), Inches(11.5), Inches(0.4), DEPT, 16, RGBColor(0xBF, 0xDB, 0xFE), False, PP_ALIGN.CENTER)
txt(s, Inches(0.9), Inches(6.55), Inches(11.5), Inches(0.35), "❓  Questions & Answers", 18, ACCENT, True, PP_ALIGN.CENTER)
footer(s, DEPT)

prs.save(OUTPUT)
print(f"Created: {OUTPUT}")
