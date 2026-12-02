package com.fast.taqseem

import android.provider.BaseColumns

class MYDB private constructor() {
    companion object {
        const val DATABASE_NAME = "taqseem.db"
        const val DATABASE_VERSION = 1
    }

    class DRIVES_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "drives"
            const val COLUMN_ID = "id"
            const val COLUMN_CODE = "code"
            const val COLUMN_NAME = "name"
            const val COLUMN_AREA = "area"
            const val COLUMN_STARTS = "starts"
            const val COLUMN_ENDS = "ends"
            const val COLUMN_ORGANISATION = "organisation"
            const val COLUMN_NOTES = "notes"
            const val COLUMN_COORDINATOR_ID = "coordinator_id"
            const val COLUMN_COORDINATOR_NAME = "coordinator_name"
            const val COLUMN_FAMILIES = "families"
            const val COLUMN_SERVED = "served"
            const val COLUMN_VOLUNTEERS = "volunteers"
            const val COLUMN_NAMES = "names"
            const val COLUMN_TOKEN_START = "token_start"
            const val COLUMN_TOKEN_END = "token_end"
        }
    }

    class ITEMS_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "items"
            const val COLUMN_ID = "id"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_NAME = "name"
            const val COLUMN_PER_FAMILY = "per_family"
            const val COLUMN_STOCK = "stock"
        }
    }

    class MEMBERS_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "members"
            const val COLUMN_ID = "id"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_USER_ID = "user_id"
            const val COLUMN_NAME = "name"
            const val COLUMN_COORDINATOR = "coordinator"
            const val COLUMN_PENDING = "pending"
            const val COLUMN_LAST_SYNC = "last_sync"
        }
    }

    class FAMILIES_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "families"
            const val COLUMN_ID = "id"
            const val COLUMN_UID = "uid"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_TOKEN = "token"
            const val COLUMN_NAME = "name"
            const val COLUMN_CNIC = "cnic"
            const val COLUMN_PHONE = "phone"
            const val COLUMN_AREA = "area"
            const val COLUMN_MEMBERS = "members"
            const val COLUMN_NEEDS = "needs"
            const val COLUMN_URGENCY = "urgency"
            const val COLUMN_PHOTO = "photo"
            const val COLUMN_PHOTO_URL = "photo_url"
            const val COLUMN_ADDED_BY = "added_by"
            const val COLUMN_ADDED_BY_NAME = "added_by_name"
            const val COLUMN_CREATED_AT = "created_at"
            const val COLUMN_SYNCED = "synced"
        }
    }

    class HANDOVERS_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "handovers"
            const val COLUMN_ID = "id"
            const val COLUMN_UID = "uid"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_FAMILY_UID = "family_uid"
            const val COLUMN_PHOTO = "photo"
            const val COLUMN_PHOTO_URL = "photo_url"
            const val COLUMN_GIVEN_BY = "given_by"
            const val COLUMN_GIVEN_BY_NAME = "given_by_name"
            const val COLUMN_CREATED_AT = "created_at"
            const val COLUMN_SYNCED = "synced"
        }
    }

    class HANDOVER_ITEMS_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "handover_items"
            const val COLUMN_ID = "id"
            const val COLUMN_HANDOVER_UID = "handover_uid"
            const val COLUMN_ITEM_ID = "item_id"
            const val COLUMN_QTY = "qty"
            const val COLUMN_REASON = "reason"
        }
    }

    class DUPLICATES_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "duplicates"
            const val COLUMN_ID = "id"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_FAMILY_A = "family_a"
            const val COLUMN_FAMILY_B = "family_b"
            const val COLUMN_STATUS = "status"
            const val COLUMN_CREATED_AT = "created_at"
        }
    }

    class NOTIFICATIONS_TABLE : BaseColumns {
        companion object {
            const val TABLE_NAME = "notifications"
            const val COLUMN_ID = "id"
            const val COLUMN_DRIVE_ID = "drive_id"
            const val COLUMN_TYPE = "type"
            const val COLUMN_REF = "ref"
            const val COLUMN_TEXT = "text"
            const val COLUMN_FROM_NAME = "from_name"
            const val COLUMN_CREATED_AT = "created_at"
            const val COLUMN_SEEN = "seen"
        }
    }
}
