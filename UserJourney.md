# User Journey

This platform has three user journeys because there are three user types:

- Platform customer: the salon, beauty parlor, spa, or wellness business buying the SaaS.
- Tenant user: owner, manager, receptionist, stylist, finance, inventory, or support staff.
- End customer: the person booking and paying for beauty or spa services.

## 1. Business Signup / Tenant Onboarding

A salon or spa owner visits the platform site and starts signup.

They provide:

- Business name
- Desired subdomain, such as `glowspa.tkspa.com`
- Owner details
- Country, currency, and timezone
- Default branch details

The platform provisions:

- Tenant
- Tenant domain
- Default branch
- Tenant settings
- Branding defaults
- Owner account
- Trial subscription
- Audit entry
- Outbox event

After this, the business can access its workspace at:

```text
glowspa.tkspa.com
```

## 2. Owner First-Time Setup

The owner logs in and completes setup.

They configure:

- Business profile
- Logo, colors, and receipt footer
- Operating hours
- Branches
- Users and roles
- Services and prices
- Staff members
- Rooms, resources, and equipment
- Booking rules
- Payment methods, especially M-Pesa for Kenya
- Notification templates

The owner also assigns staff roles:

- Owner
- Branch Manager
- Receptionist
- Stylist
- Inventory Manager
- Finance/Payroll Manager

## 3. Daily Staff Operations

A receptionist or branch manager uses the admin/staff portal.

Common workflows:

- View today's calendar
- Create walk-ins
- Create bookings
- Reschedule appointments
- Check customers in
- Assign staff and resources
- Mark service progress
- Generate sale
- Collect payment
- Send receipt
- Handle no-shows and cancellations

A stylist sees:

- Their schedule
- Assigned customer and service
- Allowed customer notes
- Service completion flow
- Consumables used
- Rebooking prompts

A finance user sees:

- Sales
- Payment status
- Refunds
- Cash drawer sessions
- Reconciliation issues
- Branch revenue reports

## 4. End Customer Booking Journey

A customer visits the tenant booking site, for example:

```text
glowspa.tkspa.com
```

They:

1. Select branch
2. Select service
3. Select date and time
4. Optionally select staff
5. Enter phone and name
6. Confirm booking
7. Pay deposit if required
8. Receive SMS, WhatsApp, or email confirmation

The system checks:

- Branch hours
- Staff shifts
- Staff competence
- Room and resource availability
- Existing bookings
- Buffers
- Deposit policy
- Tenant booking rules

## 5. Arrival and Service Flow

When the customer arrives:

1. Receptionist checks them in
2. Stylist starts service
3. Service is completed
4. Consumables are recorded
5. Sale is finalized
6. Payment is collected
7. Receipt is sent
8. Visit history is updated
9. Loyalty and rebooking prompts are shown

This creates history for:

- Customer CRM
- Sales ledger
- Payment reconciliation
- Stock ledger
- Commission calculation
- Reporting

## 6. Payment Journey

For M-Pesa:

1. Sale is created
2. STK push is initiated
3. Payment attempt is stored
4. Callback arrives
5. Callback is validated
6. Sale balance is updated
7. Receipt event is emitted
8. Reconciliation can later verify provider truth

For cash, card, and split payments, the system still records money movement against the sale and keeps reconciliation and audit trails.

## 7. Back Office Journey

Owners and managers use dashboards to manage the business.

They review:

- Daily sales
- Payment method breakdown
- Unpaid completed bookings
- Staff performance
- No-show rate
- Customer retention
- Inventory levels
- Stock movement
- Cash drawer variance
- Commission summaries
- Branch comparisons

## 8. Subscription / SaaS Journey

The business starts on a trial or plan.

The platform enforces:

- Branch limits
- Staff limits
- Feature entitlements
- Custom domain access
- Loyalty, reporting, and WhatsApp availability
- Plan downgrade validation

If billing fails:

1. Reminders are sent
2. Grace period begins
3. Owners retain billing access
4. Operations may be restricted
5. Data is retained according to policy

## 9. Support Journey

Platform support can help tenants, but sensitive access is controlled.

Support actions require:

- Reason
- Audit trail
- Limited session
- Visible impersonation banner later
- Restricted sensitive data access

## Core Promise

For the salon or spa owner, the journey is:

```text
Sign up -> configure business -> take bookings -> serve customers -> collect payments -> manage stock/staff -> understand performance -> grow branches
```

For the end customer, the journey is:

```text
Find service -> book slot -> get reminder -> arrive -> receive service -> pay -> get receipt -> rebook
```
