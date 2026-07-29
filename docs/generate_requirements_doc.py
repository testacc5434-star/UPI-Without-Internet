"""Generate Software Requirements Specification Word document."""
from docx import Document
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from datetime import date

OUTPUT = r"C:\Users\dasmi\OneDrive\college project\UPI_Without_Internet-main\docs\UPI_Offline_Mesh_Requirements.docx"

doc = Document()

# Styles helper
def add_title(text):
    p = doc.add_heading(text, level=0)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER

def add_h1(text):
    doc.add_heading(text, level=1)

def add_h2(text):
    doc.add_heading(text, level=2)

def add_h3(text):
    doc.add_heading(text, level=3)

def add_para(text, bold=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    if bold:
        run.bold = True
    p.paragraph_format.space_after = Pt(6)
    return p

def add_bullet(text, level=0):
    doc.add_paragraph(text, style='List Bullet')

def add_number(text):
    doc.add_paragraph(text, style='List Number')

def add_table(headers, rows):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = table.rows[0].cells
    for i, h in enumerate(headers):
        hdr[i].text = h
        for p in hdr[i].paragraphs:
            for r in p.runs:
                r.bold = True
    for ri, row in enumerate(rows):
        cells = table.rows[ri + 1].cells
        for ci, val in enumerate(row):
            cells[ci].text = str(val)
    doc.add_paragraph()

# --- Document content ---
add_title("Software Requirements Specification (SRS)")
add_para("Project: Hybrid Offline UPI Payment System", bold=True)
add_para("Subtitle: Offline Wallet + Mesh Bank-Account Payment with Availability Indicator")
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run(f"Version 1.1  |  Date: {date.today().strftime('%d %B %Y')}")
doc.add_paragraph()

add_h1("1. Introduction")

add_h2("1.1 Purpose")
add_para(
    "This document defines the functional and non-functional requirements for a hybrid offline "
    "digital payment system that enables users to make UPI-style payments without continuous "
    "internet connectivity. The system combines two payment modes: (1) instant payment from a "
    "pre-funded offline wallet, and (2) deferred payment from the user's bank account via an "
    "encrypted Bluetooth mesh relay network when nearby devices are available."
)

add_h2("1.2 Scope")
add_para(
    "The solution targets low-connectivity environments such as rural villages, basements, "
    "metro stations, and crowded events. It includes a mobile user application, a Spring Boot "
    "settlement backend, a dedicated admin/support web dashboard, and a mesh relay mechanism. "
    "End users interact via mobile app only; admin and support teams use a separate web dashboard "
    "for monitoring, operations, and customer issue resolution. The system does not replace NPCI "
    "UPI infrastructure but demonstrates a research-grade prototype with production-shaped "
    "security (encryption, idempotency, replay protection)."
)

add_h2("1.3 Definitions & Acronyms")
add_table(
    ["Term", "Definition"],
    [
        ["VPA", "Virtual Payment Address (e.g., alice@demo)"],
        ["Mesh", "Device-to-device relay of encrypted payment packets via Bluetooth"],
        ["Bridge Node", "A mesh device with internet that uploads packets to backend"],
        ["Offline Wallet", "Pre-loaded balance on device for instant offline payments"],
        ["Deferred Settlement", "Bank account debited only when backend receives packet"],
        ["Idempotency", "Ensuring duplicate uploads settle exactly once"],
        ["TTL", "Time-to-live: maximum hops a packet may travel in mesh"],
        ["GCM", "Galois/Counter Mode authenticated encryption"],
    ],
)

add_h2("1.4 Unique Value Proposition")
add_bullet("Dual-mode offline payments: wallet (instant) + mesh (bank account, deferred).")
add_bullet("Real-time mesh availability indicator (green/red) guides user payment mode.")
add_bullet("Village-friendly: wallet works without nearby crowd; mesh optional in dense areas.")
add_bullet("Secure relay through untrusted intermediaries using hybrid RSA + AES-GCM encryption.")
add_bullet("Idempotent backend settlement when multiple bridge nodes upload same packet.")

add_h1("2. Problem Statement")

add_h2("2.1 Real-World Problem")
add_para(
    "Unified Payments Interface (UPI) and most digital payment systems require active internet "
    "connectivity at the time of payment. Users in rural villages, underground locations, and "
    "network outage scenarios cannot complete digital transactions even when both parties have "
    "smartphones and UPI apps installed."
)

add_h2("2.2 Limitations of Existing Solutions")
add_table(
    ["Solution", "Limitation"],
    [
        ["Standard UPI", "Requires internet at payment time"],
        ["UPI Lite (offline wallet)", "Instant pay but limited to pre-loaded wallet balance only"],
        ["Stranger mesh relay only", "Requires dense device population; deferred settlement; double-payment risk"],
        ["Cash", "No digital trail; inconvenience"],
    ],
)

add_h2("2.3 Proposed Solution Summary")
add_para(
    "A hybrid offline payment framework where users pay instantly from an offline wallet when "
    "connectivity or mesh relay is unavailable, OR pay from their bank account via encrypted "
    "mesh relay when the mesh availability indicator confirms nearby relay devices exist. "
    "A settlement time window prevents delayed charges after failed/expired payments."
)

add_h1("3. Stakeholders & User Roles")

add_table(
    ["Role", "Interface", "Description"],
    [
        ["Customer (Payer)", "Mobile App", "End user who pays via offline wallet or mesh; sees only own data"],
        ["Merchant (Payee)", "Merchant App / POS", "Shopkeeper receiving payments; sees own incoming transactions"],
        ["Bridge Device", "Mobile App (background)", "Mesh participant with internet that uploads packets to backend"],
        ["Support Team", "Admin Web Dashboard", "Handles customer complaints, stuck payments, disputes, user lookup"],
        ["System Admin", "Admin Web Dashboard", "Manages users/merchants, system health, reports, configuration"],
        ["Demo Operator", "Admin Web Dashboard", "Runs mesh simulation and demonstrations (development/viva)"],
        ["Backend System", "Server (no UI)", "Settlement server: decrypt, validate, debit/credit accounts"],
    ],
)

add_h1("4. System Overview")

add_h2("4.1 High-Level Architecture")
add_para("Components:")
add_number("Mobile User App (Android/iOS) — payment initiation, wallet, mesh, indicator")
add_number("Merchant App (optional phase) — receive wallet/mesh payment confirmations")
add_number("Spring Boot Backend — REST APIs, settlement, ledger, idempotency")
add_number("Mesh Relay Layer — Bluetooth gossip between devices")
add_number("Admin / Support Web Dashboard — operations console, monitoring, support tools (web)")
add_number("Demo Mesh Simulator — virtual devices for viva demonstration (within admin dashboard)")

add_h2("4.2 Application Interface Separation")
add_para(
    "The system deliberately separates end-user and operations interfaces. Customers and merchants "
    "must NOT use the admin dashboard for payments. Admin and support staff must NOT use the "
    "customer mobile app for system management."
)
add_table(
    ["Interface", "Users", "Primary Functions"],
    [
        ["Mobile User App", "Customers", "Pay, load wallet, mesh indicator, own transaction history"],
        ["Merchant App", "Merchants", "Receive payments, QR display, own settlement status"],
        ["Admin / Support Dashboard", "Admin, Support, Demo operator", "Monitor all transactions, resolve issues, system health, demo simulation"],
    ],
)

add_h2("4.3 Payment Mode Decision Logic")
add_table(
    ["Condition", "Recommended Mode", "Indicator"],
    [
        ["Mesh unavailable (0–2 nearby devices)", "Offline Wallet only", "RED"],
        ["Mesh weak (3–4 nearby devices)", "Wallet preferred; mesh optional with warning", "YELLOW (optional)"],
        ["Mesh available (5+ nearby devices)", "Wallet OR Bank Account via mesh", "GREEN"],
        ["Wallet balance insufficient", "Mesh (bank account) if GREEN, else fail", "Depends"],
        ["Amount exceeds wallet limit", "Mesh (bank account) if GREEN", "GREEN required"],
    ],
)

add_h1("5. Functional Requirements")

add_h2("5.1 User Authentication & Account Management")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-01", "User shall register/login with mobile number and link a VPA.", "High"],
        ["FR-02", "System shall maintain user bank account balance on backend ledger.", "High"],
        ["FR-03", "System shall maintain separate offline wallet balance per user.", "High"],
        ["FR-04", "User shall view wallet balance and bank balance (bank balance when online).", "High"],
    ],
)

add_h2("5.2 Offline Wallet Module")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-10", "User shall load money into offline wallet while online (from bank account).", "High"],
        ["FR-11", "Maximum wallet balance shall be configurable (default: ₹2,000).", "High"],
        ["FR-12", "Maximum single wallet transaction shall be configurable (default: ₹500).", "High"],
        ["FR-13", "User shall pay merchant instantly from wallet without internet.", "High"],
        ["FR-14", "Wallet payment shall produce cryptographically signed receipt shown to merchant.", "High"],
        ["FR-15", "Wallet payment shall deduct balance locally immediately on payer device.", "High"],
        ["FR-16", "Wallet transactions shall queue for backend sync when internet is available.", "High"],
        ["FR-17", "System shall prevent wallet payment if balance is insufficient.", "High"],
        ["FR-18", "User shall not initiate duplicate wallet payment to same merchant while one is pending.", "Medium"],
    ],
)

add_h2("5.3 Mesh Payment Module (Bank Account)")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-20", "User shall pay from bank account via mesh when mesh indicator is GREEN.", "High"],
        ["FR-21", "Payment shall be encrypted with server public key (hybrid RSA-OAEP + AES-256-GCM).", "High"],
        ["FR-22", "Encrypted packet shall include: sender VPA, receiver VPA, amount, PIN hash, nonce, signedAt.", "High"],
        ["FR-23", "Packet shall propagate device-to-device via Bluetooth gossip with TTL hop limit.", "High"],
        ["FR-24", "Bridge device shall upload packet to backend when internet is available.", "High"],
        ["FR-25", "Mesh payment status shall be PENDING until backend confirms SETTLED or FAILED.", "High"],
        ["FR-26", "Mesh payment shall expire if not settled within settlement window (default: 10 minutes).", "High"],
        ["FR-27", "Expired mesh payments shall NOT debit bank account.", "High"],
        ["FR-28", "UI shall warn user not to pay cash while mesh payment is PENDING.", "High"],
        ["FR-29", "User may cancel pending mesh payment before upload (optional).", "Medium"],
    ],
)

add_h2("5.4 Mesh Availability Indicator")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-30", "App shall display mesh status indicator at top-right of screen.", "High"],
        ["FR-31", "GREEN: sufficient nearby mesh-capable devices detected (default threshold: 5+).", "High"],
        ["FR-32", "RED: insufficient nearby devices; mesh bank payment disabled.", "High"],
        ["FR-33", "YELLOW (optional): weak mesh (3–4 devices); show caution before mesh pay.", "Medium"],
        ["FR-34", "Indicator shall refresh periodically via Bluetooth device scan.", "High"],
        ["FR-35", "Tapping indicator shall show explanation and nearby device count.", "Medium"],
    ],
)

add_h2("5.5 Merchant / Payee Requirements")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-40", "Merchant shall have registered VPA and merchant app or POS view.", "High"],
        ["FR-41", "Merchant shall receive instant confirmation for wallet payments.", "High"],
        ["FR-42", "Merchant shall see PENDING/SETTLED status for mesh payments.", "High"],
        ["FR-43", "Merchant may display QR code encoding VPA and optional amount.", "Medium"],
        ["FR-44", "Merchant app shall sync received payments to backend when online.", "High"],
    ],
)

add_h2("5.6 Backend Settlement")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-50", "Backend shall expose /api/bridge/ingest for mesh packet upload.", "High"],
        ["FR-51", "Backend shall compute SHA-256 hash of ciphertext for idempotency key.", "High"],
        ["FR-52", "Backend shall accept only first claim of each packet hash (atomic compare-and-set).", "High"],
        ["FR-53", "Duplicate concurrent uploads shall return DUPLICATE_DROPPED without double debit.", "High"],
        ["FR-54", "Backend shall decrypt and verify GCM authentication tag.", "High"],
        ["FR-55", "Backend shall reject packets older than max age / outside settlement window.", "High"],
        ["FR-56", "Backend shall reject replayed packets (duplicate nonce/ciphertext).", "High"],
        ["FR-57", "On success: debit sender, credit receiver, write immutable transaction ledger.", "High"],
        ["FR-58", "On insufficient balance: mark transaction REJECTED.", "High"],
        ["FR-59", "Backend shall sync wallet transactions from mobile when uploaded.", "High"],
    ],
)

add_h2("5.7 Admin & Support Web Dashboard — General")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-60", "System shall provide a separate web-based admin/support dashboard (not mobile app).", "High"],
        ["FR-61", "Dashboard shall require authenticated login with role-based access (Admin vs Support).", "High"],
        ["FR-62", "Support role shall have read access and limited actions; Admin shall have full access.", "High"],
        ["FR-63", "Dashboard shall NOT be used by customers or merchants for making payments.", "High"],
        ["FR-64", "Dashboard shall be responsive and usable on desktop browsers (Chrome, Edge, Firefox).", "Medium"],
        ["FR-65", "All admin actions (refund, manual adjustment) shall be audit-logged with user and timestamp.", "High"],
    ],
)

add_h2("5.8 Admin Dashboard — Transaction Monitoring")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-70", "Dashboard shall display all transactions (wallet + mesh) across all users.", "High"],
        ["FR-71", "Dashboard shall filter transactions by status: SETTLED, PENDING, EXPIRED, REJECTED, FAILED.", "High"],
        ["FR-72", "Dashboard shall filter by date range, sender VPA, receiver VPA, amount, payment mode.", "High"],
        ["FR-73", "Dashboard shall show payment mode (WALLET or MESH) for each transaction.", "High"],
        ["FR-74", "Dashboard shall display transaction detail: bridge node, hop count, packet hash, timestamps.", "Medium"],
        ["FR-75", "Dashboard shall highlight PENDING mesh payments approaching settlement window expiry.", "High"],
        ["FR-76", "Dashboard shall show DUPLICATE_DROPPED ingest events in activity/audit log.", "Medium"],
    ],
)

add_h2("5.9 Admin Dashboard — Account & User Management")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-80", "Admin shall search users by VPA, mobile number, or holder name.", "High"],
        ["FR-81", "Admin shall view user bank balance, wallet balance, and transaction history.", "High"],
        ["FR-82", "Admin shall view and manage merchant accounts separately from customers.", "High"],
        ["FR-83", "Admin shall suspend or block user/merchant accounts (with audit log).", "Medium"],
        ["FR-84", "Support shall view user account details read-only when handling tickets.", "High"],
        ["FR-85", "Admin may perform approved manual wallet adjustment with reason code (audit required).", "Medium"],
    ],
)

add_h2("5.10 Admin Dashboard — Support & Dispute Handling")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-90", "Support shall create and track support tickets linked to user VPA and transaction ID.", "High"],
        ["FR-91", "Support shall lookup payment status when customer reports 'payment stuck' or 'not received'.", "High"],
        ["FR-92", "Dashboard shall show whether mesh payment is PENDING, SETTLED, EXPIRED, or REJECTED for dispute resolution.", "High"],
        ["FR-93", "Support shall advise customer correctly: EXPIRED = not charged; PENDING = wait; SETTLED = completed.", "High"],
        ["FR-94", "Admin shall initiate refund or reversal for verified duplicate/erroneous payments (with approval workflow).", "Medium"],
        ["FR-95", "Dashboard shall record dispute resolution notes and resolution outcome.", "Medium"],
        ["FR-96", "Support shall view idempotency log to confirm customer was not double-charged on mesh.", "High"],
    ],
)

add_h2("5.11 Admin Dashboard — System Health & Mesh Operations")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-100", "Dashboard shall display system health: backend status, idempotency cache size, error rates.", "High"],
        ["FR-101", "Dashboard shall show mesh topology: virtual/real devices, packet counts, bridge nodes.", "High"],
        ["FR-102", "Dashboard shall show count of INVALID and DUPLICATE_DROPPED ingest events.", "Medium"],
        ["FR-103", "Admin shall receive alerts on spike in FAILED/INVALID transactions (configurable threshold).", "Medium"],
        ["FR-104", "Dashboard shall display wallet vs mesh payment volume split (reporting).", "Medium"],
        ["FR-105", "Demo mode: dashboard shall simulate mesh inject/gossip/flush/reset for viva demonstration.", "Medium"],
        ["FR-106", "Demo mode shall be restricted to Admin/Demo Operator role only.", "Medium"],
    ],
)

add_h2("5.12 Admin Dashboard — Reports & Audit")
add_table(
    ["ID", "Requirement", "Priority"],
    [
        ["FR-110", "Admin shall generate daily settlement summary report.", "Medium"],
        ["FR-111", "Admin shall export transaction data to CSV/PDF.", "Medium"],
        ["FR-112", "Dashboard shall show audit trail of all admin/support actions.", "High"],
        ["FR-113", "Admin shall view expired and rejected transaction trends over time.", "Medium"],
        ["FR-114", "Admin shall view rural (wallet) vs urban (mesh) payment distribution report.", "Low"],
    ],
)

add_h1("6. Non-Functional Requirements")

add_table(
    ["ID", "Category", "Requirement"],
    [
        ["NFR-01", "Security", "All mesh payloads encrypted; private key only on server"],
        ["NFR-02", "Security", "PIN stored as SHA-256 hash only, never plaintext on server"],
        ["NFR-03", "Reliability", "Idempotent settlement under concurrent bridge uploads"],
        ["NFR-04", "Performance", "Wallet payment confirmation < 2 seconds on device"],
        ["NFR-05", "Performance", "Backend ingest response < 500ms under demo load"],
        ["NFR-06", "Usability", "Clear PENDING/SUCCESS/FAILED/EXPIRED states on all payments"],
        ["NFR-07", "Usability", "Mesh indicator visible on all payment screens"],
        ["NFR-08", "Scalability", "Backend designed for horizontal scaling (Redis idempotency in production)"],
        ["NFR-09", "Compatibility", "Android 8+; Bluetooth LE support required for mesh"],
        ["NFR-10", "Maintainability", "Modular services: wallet, mesh, crypto, settlement"],
        ["NFR-11", "Availability", "Backend target 99.9% (production); demo uses embedded H2"],
        ["NFR-12", "Compliance", "Prototype; production requires NPCI/bank KYC integration"],
        ["NFR-13", "Security", "Admin dashboard requires authentication; role-based access control"],
        ["NFR-14", "Security", "Support staff cannot perform refunds without admin approval (configurable)"],
        ["NFR-15", "Audit", "All admin/support actions logged with actor, action, target, timestamp"],
    ],
)

add_h1("7. User Interface Requirements")

add_h2("7.1 Mobile App Screens")
add_number("Home — balance, mesh indicator (top-right), quick pay")
add_number("Load Wallet — top-up from bank account (online required)")
add_number("Pay — scan QR / enter VPA, amount, PIN; choose Wallet or Bank (mesh)")
add_number("Payment Status — PENDING with countdown / SUCCESS / FAILED / EXPIRED")
add_number("Transaction History — wallet and mesh transactions")
add_number("Mesh Info — tap indicator for nearby device count and explanation")

add_h2("7.2 Mesh Indicator Specification")
add_table(
    ["State", "Color", "Icon", "Meaning", "Bank Mesh Pay"],
    [
        ["Available", "Green", "●", "5+ nearby mesh devices", "Enabled"],
        ["Weak", "Yellow", "●", "3–4 nearby devices (optional)", "Enabled with warning"],
        ["Unavailable", "Red", "●", "0–2 nearby devices", "Disabled"],
    ],
)

add_h2("7.3 Payment Status Messages")
add_table(
    ["Status", "User Message", "Merchant Message"],
    [
        ["Wallet SUCCESS", "Paid ₹X from wallet", "Received ₹X (wallet)"],
        ["Mesh PENDING", "Payment pending — do not pay again (MM:SS left)", "Awaiting confirmation"],
        ["Mesh SETTLED", "Payment successful — ₹X debited", "Received ₹X (confirmed)"],
        ["Mesh EXPIRED", "Payment expired — not charged", "Payment not received"],
        ["Mesh REJECTED", "Payment failed — insufficient balance", "Payment failed"],
    ],
)

add_h2("7.4 Admin / Support Dashboard Screens")
add_number("Login — admin/support authentication with role selection")
add_number("Overview / Home — KPI cards: total transactions, pending count, wallet vs mesh split, system health")
add_number("Transactions — searchable/filterable ledger of all wallet and mesh payments")
add_number("Transaction Detail — full payment info, status timeline, idempotency and bridge data")
add_number("Users & Accounts — search user/merchant, view balances and history")
add_number("Support Tickets — create, assign, track, and resolve customer issues")
add_number("Disputes — pending/expired/rejected payment disputes and resolution workflow")
add_number("Mesh Monitor — device topology, packet counts, bridge status, idempotency cache")
add_number("Demo Simulator — inject/gossip/flush/reset (Admin/Demo Operator role only)")
add_number("Reports — daily settlement, export CSV/PDF, trend charts")
add_number("Audit Log — all admin/support actions with timestamp and actor")
add_number("Settings — settlement window, wallet limits, alert thresholds (Admin only)")

add_h2("7.5 Admin Dashboard Role Permissions")
add_table(
    ["Feature", "Support", "Admin", "Demo Operator"],
    [
        ["View all transactions", "Yes", "Yes", "Yes"],
        ["Search users/merchants", "Yes (read-only)", "Yes", "Yes"],
        ["Create support tickets", "Yes", "Yes", "No"],
        ["Resolve disputes / refunds", "No (view only)", "Yes", "No"],
        ["Block/suspend accounts", "No", "Yes", "No"],
        ["System settings", "No", "Yes", "No"],
        ["Mesh demo simulator", "No", "Yes", "Yes"],
        ["Export reports", "Yes", "Yes", "No"],
        ["View audit log", "Yes (own actions)", "Yes (all)", "No"],
    ],
)

add_h1("8. Data Requirements")

add_h2("8.1 Account Entity")
add_bullet("VPA (PK), holderName, bankBalance, walletBalance, version (optimistic lock)")

add_h2("8.2 Transaction Entity")
add_bullet("id, packetHash (unique), senderVpa, receiverVpa, amount, paymentMode (WALLET/MESH)")
add_bullet("status (SETTLED/REJECTED/PENDING/EXPIRED), signedAt, settledAt, bridgeNodeId, hopCount")

add_h2("8.3 Mesh Packet (wire format)")
add_bullet("packetId (UUID), ttl (int), createdAt (epoch ms), ciphertext (base64)")

add_h2("8.4 Payment Instruction (encrypted payload)")
add_bullet("senderVpa, receiverVpa, amount, pinHash, nonce (UUID), signedAt (epoch ms)")

add_h2("8.5 Support Ticket Entity")
add_bullet("ticketId, userVpa, transactionId (optional), category, description, status (OPEN/IN_PROGRESS/RESOLVED)")
add_bullet("assignedTo, createdAt, resolvedAt, resolutionNotes, createdBy (support agent id)")

add_h2("8.6 Admin Audit Log Entity")
add_bullet("auditId, actorId, actorRole, action, targetType, targetId, details, timestamp")

add_h1("9. External Interface Requirements")

add_h2("9.1 REST API (Backend)")
add_table(
    ["Method", "Endpoint", "Description"],
    [
        ["GET", "/api/server-key", "Server RSA public key for encryption"],
        ["GET", "/api/accounts", "List accounts and balances"],
        ["GET", "/api/transactions", "Recent transactions"],
        ["GET", "/api/mesh/state", "Mesh simulator state (demo)"],
        ["GET", "/api/mesh/availability", "Nearby device count / mesh status (mobile)"],
        ["POST", "/api/wallet/load", "Load wallet from bank account"],
        ["POST", "/api/wallet/pay", "Record wallet payment + sync"],
        ["POST", "/api/demo/send", "Simulate mesh payment injection (demo)"],
        ["POST", "/api/mesh/gossip", "Run gossip round (demo)"],
        ["POST", "/api/mesh/flush", "Bridge upload (demo)"],
        ["POST", "/api/bridge/ingest", "Production mesh packet ingestion"],
        ["POST", "/api/mesh/reset", "Reset mesh and idempotency cache (demo)"],
    ],
)

add_h2("9.2 Admin / Support REST API (Planned)")
add_table(
    ["Method", "Endpoint", "Description"],
    [
        ["POST", "/api/admin/login", "Admin/support authentication"],
        ["GET", "/api/admin/transactions", "All transactions with filters (status, date, VPA, mode)"],
        ["GET", "/api/admin/transactions/{id}", "Transaction detail with full audit trail"],
        ["GET", "/api/admin/users", "Search users and merchants"],
        ["GET", "/api/admin/users/{vpa}", "User account detail and history"],
        ["POST", "/api/admin/users/{vpa}/suspend", "Suspend user account (admin only)"],
        ["POST", "/api/admin/tickets", "Create support ticket"],
        ["GET", "/api/admin/tickets", "List support tickets with filters"],
        ["PATCH", "/api/admin/tickets/{id}", "Update ticket status and resolution"],
        ["POST", "/api/admin/refunds", "Initiate refund (admin only, audit logged)"],
        ["GET", "/api/admin/health", "System health and mesh statistics"],
        ["GET", "/api/admin/reports/daily", "Daily settlement summary"],
        ["GET", "/api/admin/audit-log", "Admin action audit trail"],
        ["GET", "/api/admin/export/transactions", "Export transactions CSV/PDF"],
    ],
)

add_h2("9.3 Bluetooth Interface")
add_bullet("BLE scanning for nearby devices running the app")
add_bullet("GATT or Wi-Fi Direct for packet gossip (production mobile app)")
add_bullet("Simulator uses software virtual devices (current demo)")

add_h1("10. Business Rules")

add_number("Wallet payments are instant and do not require mesh availability.")
add_number("Mesh bank-account payments require GREEN mesh indicator.")
add_number("Mesh payments must settle within settlement window (default 10 minutes) or expire.")
add_number("User must not be double-charged: idempotency on ciphertext hash for mesh.")
add_number("Wallet max balance: ₹2,000; max transaction: ₹500 (configurable).")
add_number("Mesh packet max age: 24 hours absolute; settlement window: 10 minutes for shop scenario.")
add_number("Sender and receiver VPA must differ.")
add_number("Insufficient bank balance at settlement time results in REJECTED status.")

add_h1("11. Use Cases")

add_h2("11.1 UC-01: Village Shop Payment (Wallet)")
add_para("Actor: Customer, Merchant")
add_number("Customer has ₹800 in offline wallet.")
add_number("Mesh indicator shows RED (few devices in village).")
add_number("Customer pays ₹150 from wallet at kirana store.")
add_number("Instant SUCCESS on both phones; merchant sees signed receipt.")
add_number("Merchant phone syncs transaction when signal returns at night.")

add_h2("11.2 UC-02: City Mall Payment (Mesh — Bank Account)")
add_para("Actor: Customer, Stranger devices, Bridge, Backend")
add_number("Customer wallet empty; mesh indicator GREEN (crowded mall).")
add_number("Customer pays ₹500 from bank account via mesh.")
add_number("Encrypted packet gossips to nearby devices.")
add_number("Bridge phone with 4G uploads to backend within 5 minutes.")
add_number("Backend settles: customer debited, merchant credited; status SETTLED.")

add_h2("11.3 UC-03: Mesh Payment Expires (Prevent Double Pay)")
add_number("Customer initiates mesh payment; status PENDING with 10-minute timer.")
add_number("No bridge upload occurs within window.")
add_number("Payment status changes to EXPIRED; no bank debit.")
add_number("Customer may safely pay via wallet or cash.")

add_h2("11.4 UC-04: Duplicate Bridge Upload (Idempotency)")
add_number("Three bridge devices upload same ciphertext simultaneously.")
add_number("Backend accepts first; returns DUPLICATE_DROPPED for others.")
add_number("Customer debited exactly once.")

add_h2("11.5 UC-05: Support — Customer Reports Stuck Mesh Payment")
add_para("Actor: Customer, Support Agent, Admin Dashboard")
add_number("Customer calls support: 'I paid 30 minutes ago, merchant says no money.'")
add_number("Support agent searches customer VPA on admin dashboard.")
add_number("Agent finds mesh transaction: status EXPIRED (settlement window passed).")
add_number("Agent confirms no bank debit occurred; advises customer payment failed safely.")
add_number("Agent creates ticket, marks RESOLVED; notes recorded in audit log.")

add_h2("11.6 UC-06: Support — Double Payment Dispute")
add_para("Actor: Customer, Support Agent, Admin")
add_number("Customer claims deducted twice for one purchase.")
add_number("Support views transaction and idempotency log on dashboard.")
add_number("Dashboard shows one SETTLED + two DUPLICATE_DROPPED for same packet hash.")
add_number("Support confirms single debit; explains to customer. Ticket closed.")
add_number("If genuine duplicate found, Admin initiates refund via dashboard.")

add_h2("11.7 UC-07: Admin — Daily Monitoring")
add_para("Actor: System Admin")
add_number("Admin logs into dashboard overview.")
add_number("Reviews pending mesh payments nearing expiry.")
add_number("Checks INVALID packet spike alert.")
add_number("Exports daily settlement report for management.")
add_number("Reviews support tickets queue and assigns unresolved cases.")

add_h1("12. System Constraints")

add_bullet("Requires JDK 17+ for backend; Android 8+ for mobile mesh.")
add_bullet("Prototype uses H2 in-memory DB; production requires PostgreSQL/MySQL.")
add_bullet("Prototype uses ConcurrentHashMap for idempotency; production requires Redis.")
add_bullet("Not integrated with NPCI; demo accounts only.")
add_bullet("Real Bluetooth mesh on mobile is complex (background BLE limits on Android/iOS).")

add_h1("13. Assumptions & Dependencies")

add_bullet("Users preload wallet while they have internet access.")
add_bullet("Merchants have smartphone with merchant app for wallet confirmation.")
add_bullet("At least one device eventually gets internet for mesh settlement OR wallet sync.")
add_bullet("Customers install and register on the same app ecosystem.")
add_bullet("Spring Boot backend is reachable by bridge devices when online.")

add_h1("14. Out of Scope (Phase 1)")

add_bullet("NPCI / real bank integration and KYC")
add_bullet("iOS production BLE mesh (complex peripheral restrictions)")
add_bullet("USSD/feature phone support")
add_bullet("Full merchant POS hardware integration")
add_bullet("Full refund automation with bank/NPCI (admin UI planned; bank integration out of scope)")
add_bullet("Direct Bluetooth phone-to-phone (may be Phase 2 enhancement)")

add_h1("15. Known Limitations (Honest Disclosure)")

add_table(
    ["Limitation", "Mitigation"],
    [
        ["Mesh requires nearby devices with app installed", "Wallet primary mode; mesh only when indicator GREEN"],
        ["Mesh payment is deferred, not instant", "Settlement window + clear PENDING UI; wallet for instant"],
        ["Double payment (cash + mesh) risk", "Time limit, expiry, merchant wait policy"],
        ["Sender may lack funds at settlement time", "REJECTED status; merchant sees failed payment"],
        ["Sparse village: mesh rarely available", "Wallet is primary; mesh optional"],
        ["Stranger relay privacy metadata", "Encryption; production needs regulatory review"],
    ],
)

add_h1("16. Implementation Phases")

add_h2("Phase 1 — Current / Backend Demo (Completed)")
add_bullet("Spring Boot backend with encryption, idempotency, settlement")
add_bullet("Admin web dashboard prototype: balances, ledger, mesh simulator, activity log")
add_bullet("Demo accounts and REST APIs")

add_h2("Phase 2 — Wallet & Configuration")
add_bullet("Wallet balance on accounts; load/pay/sync APIs")
add_bullet("Settlement time window (10 minutes) for mesh")
add_bullet("EXPIRED status and pending timer logic")

add_h2("Phase 3 — Mobile User App")
add_bullet("Wallet pay, mesh pay, mesh indicator (green/red)")
add_bullet("QR scan for merchant VPA")
add_bullet("Payment status screens and transaction history")

add_h2("Phase 4 — Admin & Support Dashboard (Production Operations)")
add_bullet("Admin login and role-based access (Admin, Support, Demo Operator)")
add_bullet("Transaction search/filter and user lookup")
add_bullet("Support ticket system and dispute resolution workflow")
add_bullet("System health monitoring, alerts, and audit log")
add_bullet("Reports and CSV/PDF export")

add_h2("Phase 5 — Production Hardening")
add_bullet("Real BLE mesh on Android")
add_bullet("Redis idempotency, PostgreSQL, mutual TLS for bridges")
add_bullet("Merchant app and agent sync for rural hubs")

add_h1("17. Success Criteria")

add_number("User can pay offline via wallet instantly with no internet.")
add_number("User can pay from bank account via mesh when indicator is GREEN.")
add_number("Mesh indicator correctly reflects simulated/nearby device availability.")
add_number("Expired mesh payments do not debit bank account.")
add_number("Concurrent duplicate mesh uploads settle exactly once (proven by test).")
add_number("Tampered ciphertext rejected; replayed packets rejected.")
add_number("Dashboard demonstrates full pipeline for viva/demo.")
add_number("Admin dashboard displays all transactions and supports user lookup.")
add_number("Support team can identify PENDING/EXPIRED/SETTLED status for dispute resolution.")
add_number("Admin actions are audit-logged.")
add_number("Role-based access separates Support (read + tickets) from Admin (full control).")

add_h1("18. Appendix A — Configuration Parameters")

add_table(
    ["Parameter", "Default", "Description"],
    [
        ["wallet.max-balance", "2000", "Maximum offline wallet balance (INR)"],
        ["wallet.max-transaction", "500", "Maximum single wallet payment (INR)"],
        ["mesh.settlement-window-seconds", "600", "Mesh payment must settle within 10 min"],
        ["mesh.packet-max-age-seconds", "86400", "Absolute packet rejection age (24h)"],
        ["mesh.ttl-default", "5", "Default hop limit for mesh packets"],
        ["mesh.availability-green-threshold", "5", "Nearby devices for GREEN indicator"],
        ["mesh.availability-yellow-threshold", "3", "Nearby devices for YELLOW indicator"],
        ["upi.mesh.idempotency-ttl-seconds", "86400", "Idempotency cache retention"],
    ],
)

add_h1("19. Appendix B — Admin Dashboard Module Summary")

add_table(
    ["Module", "Purpose", "Primary Users"],
    [
        ["Overview / KPIs", "System snapshot: txns, pending, health", "Admin, Support"],
        ["Transaction Monitor", "All payments, filters, status tracking", "Admin, Support"],
        ["User & Merchant Management", "Account lookup, suspend, balances", "Admin, Support (read-only)"],
        ["Support Tickets", "Customer issue tracking and resolution", "Support, Admin"],
        ["Disputes & Refunds", "Double-pay, stuck payment, refund workflow", "Admin"],
        ["Mesh Monitor", "Device topology, bridge health, cache size", "Admin, Demo Operator"],
        ["Demo Simulator", "Inject/gossip/flush for viva demo", "Demo Operator, Admin"],
        ["Reports & Export", "Daily settlement, CSV/PDF", "Admin"],
        ["Audit Log", "All admin/support actions", "Admin"],
        ["Settings", "Wallet limits, settlement window, alerts", "Admin"],
    ],
)

add_h1("20. Appendix C — Viva Positioning Statement")

add_para(
    "This project does not claim to replace UPI or UPI Lite. It proposes a hybrid offline "
    "payment framework: UPI Lite-style wallet for instant payments everywhere (especially villages), "
    "plus an optional encrypted mesh path for bank-account payments when nearby relay devices are "
    "detected (especially dense urban areas). The mesh availability indicator, settlement time "
    "window, idempotent backend, and dedicated admin/support dashboard for operations and dispute "
    "resolution are the primary contributions alongside honest analysis of real-world limitations."
)

doc.add_paragraph()
p = doc.add_paragraph("— End of Document —")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER

doc.save(OUTPUT)
print(f"Created: {OUTPUT}")
