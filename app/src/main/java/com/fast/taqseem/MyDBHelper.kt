package com.fast.taqseem

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyDBHelper(context: Context) : SQLiteOpenHelper(context, MYDB.DATABASE_NAME, null, MYDB.DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE " + MYDB.DRIVES_TABLE.TABLE_NAME
                + " ("
                + MYDB.DRIVES_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY, "
                + MYDB.DRIVES_TABLE.COLUMN_CODE + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_NAME + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_AREA + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_STARTS + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_ENDS + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_ORGANISATION + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_NOTES + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_ID + " INTEGER, "
                + MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_NAME + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_FAMILIES + " INTEGER, "
                + MYDB.DRIVES_TABLE.COLUMN_SERVED + " INTEGER, "
                + MYDB.DRIVES_TABLE.COLUMN_VOLUNTEERS + " INTEGER, "
                + MYDB.DRIVES_TABLE.COLUMN_NAMES + " TEXT, "
                + MYDB.DRIVES_TABLE.COLUMN_TOKEN_START + " INTEGER, "
                + MYDB.DRIVES_TABLE.COLUMN_TOKEN_END + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.ITEMS_TABLE.TABLE_NAME
                + " ("
                + MYDB.ITEMS_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY, "
                + MYDB.ITEMS_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.ITEMS_TABLE.COLUMN_NAME + " TEXT, "
                + MYDB.ITEMS_TABLE.COLUMN_PER_FAMILY + " INTEGER, "
                + MYDB.ITEMS_TABLE.COLUMN_STOCK + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.MEMBERS_TABLE.TABLE_NAME
                + " ("
                + MYDB.MEMBERS_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MYDB.MEMBERS_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.MEMBERS_TABLE.COLUMN_USER_ID + " INTEGER, "
                + MYDB.MEMBERS_TABLE.COLUMN_NAME + " TEXT, "
                + MYDB.MEMBERS_TABLE.COLUMN_COORDINATOR + " INTEGER, "
                + MYDB.MEMBERS_TABLE.COLUMN_PENDING + " INTEGER, "
                + MYDB.MEMBERS_TABLE.COLUMN_LAST_SYNC + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.FAMILIES_TABLE.TABLE_NAME
                + " ("
                + MYDB.FAMILIES_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MYDB.FAMILIES_TABLE.COLUMN_UID + " TEXT UNIQUE, "
                + MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.FAMILIES_TABLE.COLUMN_TOKEN + " INTEGER, "
                + MYDB.FAMILIES_TABLE.COLUMN_NAME + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_CNIC + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_PHONE + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_AREA + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_MEMBERS + " INTEGER, "
                + MYDB.FAMILIES_TABLE.COLUMN_NEEDS + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_URGENCY + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_PHOTO + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY + " INTEGER, "
                + MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY_NAME + " TEXT, "
                + MYDB.FAMILIES_TABLE.COLUMN_CREATED_AT + " INTEGER, "
                + MYDB.FAMILIES_TABLE.COLUMN_SYNCED + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.HANDOVERS_TABLE.TABLE_NAME
                + " ("
                + MYDB.HANDOVERS_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MYDB.HANDOVERS_TABLE.COLUMN_UID + " TEXT UNIQUE, "
                + MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID + " TEXT, "
                + MYDB.HANDOVERS_TABLE.COLUMN_PHOTO + " TEXT, "
                + MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL + " TEXT, "
                + MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY + " INTEGER, "
                + MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY_NAME + " TEXT, "
                + MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT + " INTEGER, "
                + MYDB.HANDOVERS_TABLE.COLUMN_SYNCED + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME
                + " ("
                + MYDB.HANDOVER_ITEMS_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MYDB.HANDOVER_ITEMS_TABLE.COLUMN_HANDOVER_UID + " TEXT, "
                + MYDB.HANDOVER_ITEMS_TABLE.COLUMN_ITEM_ID + " INTEGER, "
                + MYDB.HANDOVER_ITEMS_TABLE.COLUMN_QTY + " INTEGER, "
                + MYDB.HANDOVER_ITEMS_TABLE.COLUMN_REASON + " TEXT)")

        db.execSQL("CREATE TABLE " + MYDB.DUPLICATES_TABLE.TABLE_NAME
                + " ("
                + MYDB.DUPLICATES_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY, "
                + MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_A + " TEXT, "
                + MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_B + " TEXT, "
                + MYDB.DUPLICATES_TABLE.COLUMN_STATUS + " TEXT, "
                + MYDB.DUPLICATES_TABLE.COLUMN_CREATED_AT + " INTEGER)")

        db.execSQL("CREATE TABLE " + MYDB.NOTIFICATIONS_TABLE.TABLE_NAME
                + " ("
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_ID + " INTEGER PRIMARY KEY, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID + " INTEGER, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_TYPE + " TEXT, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_REF + " TEXT, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_TEXT + " TEXT, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_FROM_NAME + " TEXT, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_CREATED_AT + " INTEGER, "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN + " INTEGER)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.DRIVES_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.ITEMS_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.MEMBERS_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.FAMILIES_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.HANDOVERS_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.DUPLICATES_TABLE.TABLE_NAME)
        db.execSQL("DROP TABLE IF EXISTS " + MYDB.NOTIFICATIONS_TABLE.TABLE_NAME)
        onCreate(db)
    }

    fun saveDrive(drive: Drive) {
        var db = writableDatabase
        db.delete(MYDB.DRIVES_TABLE.TABLE_NAME, MYDB.DRIVES_TABLE.COLUMN_ID + "=?", arrayOf(drive.id.toString()))
        var cv = ContentValues()
        cv.put(MYDB.DRIVES_TABLE.COLUMN_ID, drive.id)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_CODE, drive.code)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_NAME, drive.name)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_AREA, drive.area)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_STARTS, drive.starts)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_ENDS, drive.ends)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_ORGANISATION, drive.organisation)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_NOTES, drive.notes)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_ID, drive.coordinatorId)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_NAME, drive.coordinatorName)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_FAMILIES, drive.families)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_SERVED, drive.served)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_VOLUNTEERS, drive.volunteers)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_NAMES, drive.names)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_TOKEN_START, drive.tokenStart)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_TOKEN_END, drive.tokenEnd)
        db.insert(MYDB.DRIVES_TABLE.TABLE_NAME, null, cv)
    }

    fun readDrive(cursor: Cursor): Drive {
        var drive = Drive()
        drive.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_ID))
        drive.code = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_CODE))
        drive.name = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_NAME))
        drive.area = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_AREA))
        drive.starts = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_STARTS))
        drive.ends = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_ENDS))
        drive.organisation = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_ORGANISATION))
        drive.notes = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_NOTES))
        drive.coordinatorId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_ID))
        drive.coordinatorName = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_NAME))
        drive.families = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_FAMILIES))
        drive.served = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_SERVED))
        drive.volunteers = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_VOLUNTEERS))
        drive.names = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_NAMES))
        drive.tokenStart = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_TOKEN_START))
        drive.tokenEnd = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DRIVES_TABLE.COLUMN_TOKEN_END))
        return drive
    }

    fun getDrive(id: Int): Drive? {
        var db = readableDatabase
        var cursor = db.query(
            MYDB.DRIVES_TABLE.TABLE_NAME,
            null,
            MYDB.DRIVES_TABLE.COLUMN_ID + "=?",
            arrayOf(id.toString()),
            null, null,
            null)
        var drive: Drive? = null
        if (cursor.moveToFirst()) {
            drive = readDrive(cursor)
        }
        cursor.close()
        return drive
    }

    fun getMyDrives(coordinatorId: Int): ArrayList<Drive> {
        var drives = ArrayList<Drive>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.DRIVES_TABLE.TABLE_NAME,
            null,
            MYDB.DRIVES_TABLE.COLUMN_COORDINATOR_ID + "=?",
            arrayOf(coordinatorId.toString()),
            null, null,
            MYDB.DRIVES_TABLE.COLUMN_STARTS + " DESC")
        if (cursor.moveToFirst()) {
            do {
                drives.add(readDrive(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return drives
    }

    fun saveItems(driveId: Int, items: ArrayList<Item>) {
        var db = writableDatabase
        db.delete(MYDB.ITEMS_TABLE.TABLE_NAME, MYDB.ITEMS_TABLE.COLUMN_DRIVE_ID + "=?", arrayOf(driveId.toString()))
        for (item in items) {
            var cv = ContentValues()
            cv.put(MYDB.ITEMS_TABLE.COLUMN_ID, item.id)
            cv.put(MYDB.ITEMS_TABLE.COLUMN_DRIVE_ID, driveId)
            cv.put(MYDB.ITEMS_TABLE.COLUMN_NAME, item.name)
            cv.put(MYDB.ITEMS_TABLE.COLUMN_PER_FAMILY, item.perFamily)
            cv.put(MYDB.ITEMS_TABLE.COLUMN_STOCK, item.stock)
            db.insert(MYDB.ITEMS_TABLE.TABLE_NAME, null, cv)
        }
    }

    fun getItems(driveId: Int): ArrayList<Item> {
        var items = ArrayList<Item>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.ITEMS_TABLE.TABLE_NAME,
            null,
            MYDB.ITEMS_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.ITEMS_TABLE.COLUMN_ID)
        if (cursor.moveToFirst()) {
            do {
                var item = Item()
                item.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.ITEMS_TABLE.COLUMN_ID))
                item.driveId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.ITEMS_TABLE.COLUMN_DRIVE_ID))
                item.name = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.ITEMS_TABLE.COLUMN_NAME))
                item.perFamily = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.ITEMS_TABLE.COLUMN_PER_FAMILY))
                item.stock = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.ITEMS_TABLE.COLUMN_STOCK))
                items.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return items
    }

    fun insertFamily(family: Family): Long {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_UID, family.uid)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID, family.driveId)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_TOKEN, family.token.toInt())
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_NAME, family.name)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_CNIC, family.cnic)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHONE, family.phone)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_AREA, family.area)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_MEMBERS, family.members)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_NEEDS, family.needs)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_URGENCY, family.urgency)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO, family.photo)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL, family.photoUrl)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY, family.addedBy)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY_NAME, family.addedByName)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_CREATED_AT, family.createdAt)
        if (family.uploaded) {
            cv.put(MYDB.FAMILIES_TABLE.COLUMN_SYNCED, 1)
        } else {
            cv.put(MYDB.FAMILIES_TABLE.COLUMN_SYNCED, 0)
        }
        return db.insert(MYDB.FAMILIES_TABLE.TABLE_NAME, null, cv)
    }

    fun updateFamily(family: Family) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_NAME, family.name)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_CNIC, family.cnic)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHONE, family.phone)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_AREA, family.area)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_MEMBERS, family.members)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_NEEDS, family.needs)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_URGENCY, family.urgency)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO, family.photo)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL, family.photoUrl)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_SYNCED, 0)
        db.update(MYDB.FAMILIES_TABLE.TABLE_NAME, cv, MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(family.uid))
    }

    fun familyColumns(): Array<String> {
        return arrayOf(
            MYDB.FAMILIES_TABLE.COLUMN_ID,
            MYDB.FAMILIES_TABLE.COLUMN_UID,
            MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID,
            MYDB.FAMILIES_TABLE.COLUMN_TOKEN,
            MYDB.FAMILIES_TABLE.COLUMN_NAME,
            MYDB.FAMILIES_TABLE.COLUMN_CNIC,
            MYDB.FAMILIES_TABLE.COLUMN_PHONE,
            MYDB.FAMILIES_TABLE.COLUMN_AREA,
            MYDB.FAMILIES_TABLE.COLUMN_MEMBERS,
            MYDB.FAMILIES_TABLE.COLUMN_NEEDS,
            MYDB.FAMILIES_TABLE.COLUMN_URGENCY,
            MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL,
            MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY,
            MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY_NAME,
            MYDB.FAMILIES_TABLE.COLUMN_CREATED_AT,
            MYDB.FAMILIES_TABLE.COLUMN_SYNCED
        )
    }

    fun readFamily(cursor: Cursor): Family {
        var family = Family()
        family.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_ID))
        family.uid = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_UID))
        family.driveId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID))
        family.token = showToken(cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_TOKEN)))
        family.name = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_NAME))
        family.cnic = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_CNIC))
        family.phone = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_PHONE))
        family.area = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_AREA))
        family.members = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_MEMBERS))
        family.needs = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_NEEDS))
        family.urgency = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_URGENCY))
        family.photoUrl = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL))
        family.addedBy = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY))
        family.addedByName = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY_NAME))
        family.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_CREATED_AT))
        family.uploaded = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.FAMILIES_TABLE.COLUMN_SYNCED)) == 1
        var photoIndex = cursor.getColumnIndex(MYDB.FAMILIES_TABLE.COLUMN_PHOTO)
        if (photoIndex >= 0 && !cursor.isNull(photoIndex)) {
            family.photo = cursor.getString(photoIndex)
        }
        return family
    }

    fun getFamilies(driveId: Int): ArrayList<Family> {
        var families = ArrayList<Family>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.FAMILIES_TABLE.TABLE_NAME,
            familyColumns(),
            MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.FAMILIES_TABLE.COLUMN_CREATED_AT + " DESC")
        if (cursor.moveToFirst()) {
            do {
                families.add(readFamily(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        fillStatus(driveId, families)
        return families
    }

    fun getFamiliesByToken(driveId: Int): ArrayList<Family> {
        var families = ArrayList<Family>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.FAMILIES_TABLE.TABLE_NAME,
            familyColumns(),
            MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.FAMILIES_TABLE.COLUMN_TOKEN)
        if (cursor.moveToFirst()) {
            do {
                families.add(readFamily(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        fillStatus(driveId, families)
        return families
    }

    fun getFamily(uid: String): Family? {
        var db = readableDatabase
        var cursor = db.query(
            MYDB.FAMILIES_TABLE.TABLE_NAME,
            null,
            MYDB.FAMILIES_TABLE.COLUMN_UID + "=?",
            arrayOf(uid),
            null, null,
            null)
        var family: Family? = null
        if (cursor.moveToFirst()) {
            family = readFamily(cursor)
        }
        cursor.close()
        if (family != null) {
            var list = ArrayList<Family>()
            list.add(family)
            fillStatus(family.driveId, list)
        }
        return family
    }

    fun findCnic(driveId: Int, cnic: String): Family? {
        var db = readableDatabase
        var cursor = db.query(
            MYDB.FAMILIES_TABLE.TABLE_NAME,
            familyColumns(),
            MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.FAMILIES_TABLE.COLUMN_CNIC + "=?",
            arrayOf(driveId.toString(), cnic),
            null, null,
            null)
        var family: Family? = null
        if (cursor.moveToFirst()) {
            family = readFamily(cursor)
        }
        cursor.close()
        return family
    }

    fun nextToken(driveId: Int, start: Int, end: Int): Int {
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT MAX(" + MYDB.FAMILIES_TABLE.COLUMN_TOKEN + ") FROM " + MYDB.FAMILIES_TABLE.TABLE_NAME
                + " WHERE " + MYDB.FAMILIES_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.FAMILIES_TABLE.COLUMN_TOKEN + ">=? AND " + MYDB.FAMILIES_TABLE.COLUMN_TOKEN + "<=?",
            arrayOf(driveId.toString(), start.toString(), end.toString()))
        var next = start
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            next = cursor.getInt(0) + 1
        }
        cursor.close()
        return next
    }

    fun getPendingFamily(withPhotos: Boolean): Family? {
        var selection = MYDB.FAMILIES_TABLE.COLUMN_SYNCED + "=0"
        if (withPhotos) {
            selection = selection + " OR (" + MYDB.FAMILIES_TABLE.COLUMN_PHOTO + "<>'' AND " + MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL + "='')"
        }
        var db = readableDatabase
        var cursor = db.query(
            MYDB.FAMILIES_TABLE.TABLE_NAME,
            null,
            selection,
            null,
            null, null,
            MYDB.FAMILIES_TABLE.COLUMN_ID,
            "1")
        var family: Family? = null
        if (cursor.moveToFirst()) {
            family = readFamily(cursor)
        }
        cursor.close()
        return family
    }

    fun markFamilySynced(uid: String, photoUrl: String) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_SYNCED, 1)
        cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL, photoUrl)
        db.update(MYDB.FAMILIES_TABLE.TABLE_NAME, cv, MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(uid))
    }

    fun familySynced(uid: String): Int {
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT " + MYDB.FAMILIES_TABLE.COLUMN_SYNCED + " FROM " + MYDB.FAMILIES_TABLE.TABLE_NAME
                + " WHERE " + MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(uid))
        var synced = -1
        if (cursor.moveToFirst()) {
            synced = cursor.getInt(0)
        }
        cursor.close()
        return synced
    }

    fun saveServerFamilies(driveId: Int, families: ArrayList<Family>) {
        var serverUids = ArrayList<String>()
        var db = writableDatabase
        db.beginTransaction()
        try {
            for (family in families) {
                serverUids.add(family.uid)
                var synced = familySynced(family.uid)
                if (synced == -1) {
                    insertFamily(family)
                } else if (synced == 1) {
                    var cv = ContentValues()
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_TOKEN, family.token.toInt())
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_NAME, family.name)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_CNIC, family.cnic)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHONE, family.phone)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_AREA, family.area)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_MEMBERS, family.members)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_NEEDS, family.needs)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_URGENCY, family.urgency)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_PHOTO_URL, family.photoUrl)
                    cv.put(MYDB.FAMILIES_TABLE.COLUMN_ADDED_BY_NAME, family.addedByName)
                    db.update(MYDB.FAMILIES_TABLE.TABLE_NAME, cv, MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(family.uid))
                }
            }
            for (local in getFamilies(driveId)) {
                if (local.uploaded && !serverUids.contains(local.uid)) {
                    deleteFamily(local.uid)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteFamily(uid: String) {
        var db = writableDatabase
        db.delete(MYDB.FAMILIES_TABLE.TABLE_NAME, MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(uid))
    }

    fun updateTokens(driveId: Int, start: Int, end: Int) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.DRIVES_TABLE.COLUMN_TOKEN_START, start)
        cv.put(MYDB.DRIVES_TABLE.COLUMN_TOKEN_END, end)
        db.update(MYDB.DRIVES_TABLE.TABLE_NAME, cv, MYDB.DRIVES_TABLE.COLUMN_ID + "=?", arrayOf(driveId.toString()))
    }

    fun fillStatus(driveId: Int, families: ArrayList<Family>) {
        var itemCount = getItems(driveId).size
        var uids = ArrayList<String>()
        var counts = ArrayList<Int>()
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT handovers.family_uid, COUNT(DISTINCT handover_items.item_id) FROM handovers, handover_items"
                + " WHERE handover_items.handover_uid = handovers.uid AND handovers.drive_id = ? GROUP BY handovers.family_uid",
            arrayOf(driveId.toString()))
        while (cursor.moveToNext()) {
            uids.add(cursor.getString(0))
            counts.add(cursor.getInt(1))
        }
        cursor.close()

        for (family in families) {
            var got = 0
            var index = uids.indexOf(family.uid)
            if (index >= 0) {
                got = counts[index]
            }
            if (got == 0) {
                family.status = "waiting"
            } else if (got >= itemCount) {
                family.status = "served"
            } else {
                family.status = "partly"
            }
        }
    }

    fun insertHandover(handover: Handover): Long {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_UID, handover.uid)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID, handover.driveId)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID, handover.familyUid)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO, handover.photo)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL, handover.photoUrl)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY, handover.givenBy)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY_NAME, handover.givenByName)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT, handover.createdAt)
        if (handover.uploaded) {
            cv.put(MYDB.HANDOVERS_TABLE.COLUMN_SYNCED, 1)
        } else {
            cv.put(MYDB.HANDOVERS_TABLE.COLUMN_SYNCED, 0)
        }
        return db.insert(MYDB.HANDOVERS_TABLE.TABLE_NAME, null, cv)
    }

    fun insertHandoverItem(item: HandoverItem) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_HANDOVER_UID, item.handoverUid)
        cv.put(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_ITEM_ID, item.itemId)
        cv.put(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_QTY, item.qty)
        cv.put(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_REASON, item.reason)
        db.insert(MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME, null, cv)
    }

    fun handoverColumns(): Array<String> {
        return arrayOf(
            MYDB.HANDOVERS_TABLE.COLUMN_ID,
            MYDB.HANDOVERS_TABLE.COLUMN_UID,
            MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID,
            MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID,
            MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL,
            MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY,
            MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY_NAME,
            MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT,
            MYDB.HANDOVERS_TABLE.COLUMN_SYNCED
        )
    }

    fun readHandover(cursor: Cursor): Handover {
        var handover = Handover()
        handover.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_ID))
        handover.uid = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_UID))
        handover.driveId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID))
        handover.familyUid = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID))
        handover.photoUrl = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL))
        handover.givenBy = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY))
        handover.givenByName = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY_NAME))
        handover.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT))
        handover.uploaded = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_SYNCED)) == 1
        var photoIndex = cursor.getColumnIndex(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO)
        if (photoIndex >= 0 && !cursor.isNull(photoIndex)) {
            handover.photo = cursor.getString(photoIndex)
        }
        return handover
    }

    fun getHandover(uid: String): Handover? {
        var db = readableDatabase
        var cursor = db.query(
            MYDB.HANDOVERS_TABLE.TABLE_NAME,
            null,
            MYDB.HANDOVERS_TABLE.COLUMN_UID + "=?",
            arrayOf(uid),
            null, null,
            null)
        var handover: Handover? = null
        if (cursor.moveToFirst()) {
            handover = readHandover(cursor)
        }
        cursor.close()
        return handover
    }

    fun getPendingHandover(withPhotos: Boolean): Handover? {
        var selection = MYDB.HANDOVERS_TABLE.COLUMN_SYNCED + "=0"
        if (withPhotos) {
            selection = selection + " OR (" + MYDB.HANDOVERS_TABLE.COLUMN_PHOTO + "<>'' AND " + MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL + "='')"
        }
        var db = readableDatabase
        var cursor = db.query(
            MYDB.HANDOVERS_TABLE.TABLE_NAME,
            null,
            selection,
            null,
            null, null,
            MYDB.HANDOVERS_TABLE.COLUMN_ID,
            "1")
        var handover: Handover? = null
        if (cursor.moveToFirst()) {
            handover = readHandover(cursor)
        }
        cursor.close()
        return handover
    }

    fun getHandoverItems(handoverUid: String): ArrayList<HandoverItem> {
        var items = ArrayList<HandoverItem>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME,
            null,
            MYDB.HANDOVER_ITEMS_TABLE.COLUMN_HANDOVER_UID + "=?",
            arrayOf(handoverUid),
            null, null,
            MYDB.HANDOVER_ITEMS_TABLE.COLUMN_ID)
        if (cursor.moveToFirst()) {
            do {
                var item = HandoverItem()
                item.handoverUid = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_HANDOVER_UID))
                item.itemId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_ITEM_ID))
                item.qty = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_QTY))
                item.reason = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVER_ITEMS_TABLE.COLUMN_REASON))
                items.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return items
    }

    fun getFamilyHandovers(familyUid: String): ArrayList<Handover> {
        var handovers = ArrayList<Handover>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.HANDOVERS_TABLE.TABLE_NAME,
            handoverColumns(),
            MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID + "=?",
            arrayOf(familyUid),
            null, null,
            MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT + " DESC")
        if (cursor.moveToFirst()) {
            do {
                handovers.add(readHandover(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return handovers
    }

    fun lastItemRecord(familyUid: String, itemId: Int): Handover? {
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT handovers.uid FROM handovers, handover_items"
                + " WHERE handover_items.handover_uid = handovers.uid AND handovers.family_uid = ? AND handover_items.item_id = ?"
                + " ORDER BY handovers.created_at DESC LIMIT 1",
            arrayOf(familyUid, itemId.toString()))
        var uid = ""
        if (cursor.moveToFirst()) {
            uid = cursor.getString(0)
        }
        cursor.close()
        if (uid.isEmpty()) {
            return null
        }
        return getHandover(uid)
    }

    fun handedOut(driveId: Int, itemId: Int): Int {
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT SUM(handover_items.qty) FROM handovers, handover_items"
                + " WHERE handover_items.handover_uid = handovers.uid AND handovers.drive_id = ? AND handover_items.item_id = ?",
            arrayOf(driveId.toString(), itemId.toString()))
        var total = 0
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

    fun markHandoverSynced(uid: String, photoUrl: String) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_SYNCED, 1)
        cv.put(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL, photoUrl)
        db.update(MYDB.HANDOVERS_TABLE.TABLE_NAME, cv, MYDB.HANDOVERS_TABLE.COLUMN_UID + "=?", arrayOf(uid))
    }

    fun handoverSynced(uid: String): Int {
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT " + MYDB.HANDOVERS_TABLE.COLUMN_SYNCED + " FROM " + MYDB.HANDOVERS_TABLE.TABLE_NAME
                + " WHERE " + MYDB.HANDOVERS_TABLE.COLUMN_UID + "=?", arrayOf(uid))
        var synced = -1
        if (cursor.moveToFirst()) {
            synced = cursor.getInt(0)
        }
        cursor.close()
        return synced
    }

    fun saveServerHandovers(driveId: Int, handovers: ArrayList<Handover>, items: ArrayList<HandoverItem>) {
        var serverUids = ArrayList<String>()
        var db = writableDatabase
        db.beginTransaction()
        try {
            for (handover in handovers) {
                serverUids.add(handover.uid)
                var synced = handoverSynced(handover.uid)
                if (synced == -1) {
                    insertHandover(handover)
                    for (item in items) {
                        if (item.handoverUid == handover.uid) {
                            insertHandoverItem(item)
                        }
                    }
                } else if (synced == 1) {
                    var cv = ContentValues()
                    cv.put(MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID, handover.familyUid)
                    cv.put(MYDB.HANDOVERS_TABLE.COLUMN_PHOTO_URL, handover.photoUrl)
                    cv.put(MYDB.HANDOVERS_TABLE.COLUMN_GIVEN_BY_NAME, handover.givenByName)
                    db.update(MYDB.HANDOVERS_TABLE.TABLE_NAME, cv, MYDB.HANDOVERS_TABLE.COLUMN_UID + "=?", arrayOf(handover.uid))
                }
            }

            var cursor = db.query(
                MYDB.HANDOVERS_TABLE.TABLE_NAME,
                handoverColumns(),
                MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.HANDOVERS_TABLE.COLUMN_SYNCED + "=?",
                arrayOf(driveId.toString(), "1"),
                null, null,
                null)
            var gone = ArrayList<String>()
            while (cursor.moveToNext()) {
                var uid = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.HANDOVERS_TABLE.COLUMN_UID))
                if (!serverUids.contains(uid)) {
                    gone.add(uid)
                }
            }
            cursor.close()
            for (uid in gone) {
                db.delete(MYDB.HANDOVERS_TABLE.TABLE_NAME, MYDB.HANDOVERS_TABLE.COLUMN_UID + "=?", arrayOf(uid))
                db.delete(MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME, MYDB.HANDOVER_ITEMS_TABLE.COLUMN_HANDOVER_UID + "=?", arrayOf(uid))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getDriveHandovers(driveId: Int): ArrayList<Handover> {
        var handovers = ArrayList<Handover>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.HANDOVERS_TABLE.TABLE_NAME,
            handoverColumns(),
            MYDB.HANDOVERS_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.HANDOVERS_TABLE.COLUMN_CREATED_AT + " DESC")
        if (cursor.moveToFirst()) {
            do {
                handovers.add(readHandover(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return handovers
    }

    fun countPending(): Int {
        var db = readableDatabase
        var count = 0
        var cursor = db.rawQuery("SELECT COUNT(*) FROM " + MYDB.FAMILIES_TABLE.TABLE_NAME + " WHERE " + MYDB.FAMILIES_TABLE.COLUMN_SYNCED + "=0", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        cursor = db.rawQuery("SELECT COUNT(*) FROM " + MYDB.HANDOVERS_TABLE.TABLE_NAME + " WHERE " + MYDB.HANDOVERS_TABLE.COLUMN_SYNCED + "=0", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun countDuplicates(driveId: Int): Int {
        var db = readableDatabase
        var count = 0
        var cursor = db.rawQuery("SELECT COUNT(*) FROM " + MYDB.DUPLICATES_TABLE.TABLE_NAME + " WHERE "
                + MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.DUPLICATES_TABLE.COLUMN_STATUS + "=?",
            arrayOf(driveId.toString(), "pending"))
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun photoWaitingUids(): ArrayList<String> {
        var uids = ArrayList<String>()
        var db = readableDatabase
        var cursor = db.rawQuery("SELECT uid FROM families WHERE photo<>'' AND photo_url='' UNION SELECT uid FROM handovers WHERE photo<>'' AND photo_url=''", null)
        while (cursor.moveToNext()) {
            uids.add(cursor.getString(0))
        }
        cursor.close()
        return uids
    }

    fun photoWaitingBytes(): Int {
        var db = readableDatabase
        var total = 0
        var cursor = db.rawQuery("SELECT SUM(LENGTH(photo)) FROM families WHERE photo<>'' AND photo_url=''", null)
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = total + cursor.getInt(0)
        }
        cursor.close()
        cursor = db.rawQuery("SELECT SUM(LENGTH(photo)) FROM handovers WHERE photo<>'' AND photo_url=''", null)
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = total + cursor.getInt(0)
        }
        cursor.close()
        return total * 3 / 4
    }

    fun saveDuplicates(driveId: Int, duplicates: ArrayList<Duplicate>) {
        var db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(MYDB.DUPLICATES_TABLE.TABLE_NAME, MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID + "=?", arrayOf(driveId.toString()))
            for (duplicate in duplicates) {
                var cv = ContentValues()
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_ID, duplicate.id)
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID, driveId)
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_A, duplicate.familyA)
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_B, duplicate.familyB)
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_STATUS, duplicate.status)
                cv.put(MYDB.DUPLICATES_TABLE.COLUMN_CREATED_AT, duplicate.createdAt)
                db.insert(MYDB.DUPLICATES_TABLE.TABLE_NAME, null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getDuplicate(driveId: Int, id: Int): Duplicate? {
        var selection = MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.DUPLICATES_TABLE.COLUMN_STATUS + "=?"
        var args = arrayOf(driveId.toString(), "pending")
        if (id > 0) {
            selection = selection + " AND " + MYDB.DUPLICATES_TABLE.COLUMN_ID + "=?"
            args = arrayOf(driveId.toString(), "pending", id.toString())
        }
        var db = readableDatabase
        var cursor = db.query(
            MYDB.DUPLICATES_TABLE.TABLE_NAME,
            null,
            selection,
            args,
            null, null,
            MYDB.DUPLICATES_TABLE.COLUMN_ID,
            "1")
        var duplicate: Duplicate? = null
        if (cursor.moveToFirst()) {
            duplicate = Duplicate()
            duplicate.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_ID))
            duplicate.driveId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_DRIVE_ID))
            duplicate.familyA = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_A))
            duplicate.familyB = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_B))
            duplicate.status = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_STATUS))
            duplicate.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(MYDB.DUPLICATES_TABLE.COLUMN_CREATED_AT))
        }
        cursor.close()
        return duplicate
    }

    fun setDuplicateStatus(id: Int, status: String) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.DUPLICATES_TABLE.COLUMN_STATUS, status)
        db.update(MYDB.DUPLICATES_TABLE.TABLE_NAME, cv, MYDB.DUPLICATES_TABLE.COLUMN_ID + "=?", arrayOf(id.toString()))
    }

    fun mergeFamilies(duplicate: Duplicate) {
        var db = writableDatabase
        db.beginTransaction()
        try {
            var cv = ContentValues()
            cv.put(MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID, duplicate.familyA)
            db.update(MYDB.HANDOVERS_TABLE.TABLE_NAME, cv, MYDB.HANDOVERS_TABLE.COLUMN_FAMILY_UID + "=?", arrayOf(duplicate.familyB))
            db.delete(MYDB.FAMILIES_TABLE.TABLE_NAME, MYDB.FAMILIES_TABLE.COLUMN_UID + "=?", arrayOf(duplicate.familyB))
            var status = ContentValues()
            status.put(MYDB.DUPLICATES_TABLE.COLUMN_STATUS, "merged")
            db.update(MYDB.DUPLICATES_TABLE.TABLE_NAME, status,
                MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_A + "=? OR " + MYDB.DUPLICATES_TABLE.COLUMN_FAMILY_B + "=?",
                arrayOf(duplicate.familyB, duplicate.familyB))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun saveMembers(driveId: Int, members: ArrayList<Volunteer>) {
        var db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(MYDB.MEMBERS_TABLE.TABLE_NAME, MYDB.MEMBERS_TABLE.COLUMN_DRIVE_ID + "=?", arrayOf(driveId.toString()))
            for (member in members) {
                var cv = ContentValues()
                cv.put(MYDB.MEMBERS_TABLE.COLUMN_DRIVE_ID, driveId)
                cv.put(MYDB.MEMBERS_TABLE.COLUMN_USER_ID, member.userId)
                cv.put(MYDB.MEMBERS_TABLE.COLUMN_NAME, member.name)
                if (member.coordinator) {
                    cv.put(MYDB.MEMBERS_TABLE.COLUMN_COORDINATOR, 1)
                } else {
                    cv.put(MYDB.MEMBERS_TABLE.COLUMN_COORDINATOR, 0)
                }
                cv.put(MYDB.MEMBERS_TABLE.COLUMN_PENDING, member.notUploaded)
                cv.put(MYDB.MEMBERS_TABLE.COLUMN_LAST_SYNC, member.lastSync)
                db.insert(MYDB.MEMBERS_TABLE.TABLE_NAME, null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getMembers(driveId: Int): ArrayList<Volunteer> {
        var members = ArrayList<Volunteer>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.MEMBERS_TABLE.TABLE_NAME,
            null,
            MYDB.MEMBERS_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.MEMBERS_TABLE.COLUMN_ID)
        if (cursor.moveToFirst()) {
            do {
                var member = Volunteer()
                member.userId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.MEMBERS_TABLE.COLUMN_USER_ID))
                member.name = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.MEMBERS_TABLE.COLUMN_NAME))
                member.coordinator = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.MEMBERS_TABLE.COLUMN_COORDINATOR)) == 1
                member.notUploaded = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.MEMBERS_TABLE.COLUMN_PENDING))
                member.lastSync = cursor.getLong(cursor.getColumnIndexOrThrow(MYDB.MEMBERS_TABLE.COLUMN_LAST_SYNC))
                members.add(member)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return members
    }

    fun saveNotices(driveId: Int, notices: ArrayList<Notice>) {
        var db = writableDatabase
        db.beginTransaction()
        try {
            for (notice in notices) {
                var cursor = db.rawQuery("SELECT " + MYDB.NOTIFICATIONS_TABLE.COLUMN_ID + " FROM " + MYDB.NOTIFICATIONS_TABLE.TABLE_NAME
                        + " WHERE " + MYDB.NOTIFICATIONS_TABLE.COLUMN_ID + "=?", arrayOf(notice.id.toString()))
                var found = cursor.moveToFirst()
                cursor.close()
                if (!found) {
                    var cv = ContentValues()
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_ID, notice.id)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID, driveId)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_TYPE, notice.type)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_REF, notice.ref)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_TEXT, notice.text)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_FROM_NAME, notice.fromName)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_CREATED_AT, notice.createdAt)
                    cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN, 0)
                    db.insert(MYDB.NOTIFICATIONS_TABLE.TABLE_NAME, null, cv)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getNotices(driveId: Int): ArrayList<Notice> {
        var notices = ArrayList<Notice>()
        var db = readableDatabase
        var cursor = db.query(
            MYDB.NOTIFICATIONS_TABLE.TABLE_NAME,
            null,
            MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID + "=?",
            arrayOf(driveId.toString()),
            null, null,
            MYDB.NOTIFICATIONS_TABLE.COLUMN_CREATED_AT + " DESC")
        if (cursor.moveToFirst()) {
            do {
                var notice = Notice()
                notice.id = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_ID))
                notice.driveId = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID))
                notice.type = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_TYPE))
                notice.ref = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_REF))
                notice.text = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_TEXT))
                notice.fromName = cursor.getString(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_FROM_NAME))
                notice.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_CREATED_AT))
                notice.seen = cursor.getInt(cursor.getColumnIndexOrThrow(MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN)) == 1
                notices.add(notice)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return notices
    }

    fun markNoticeSeen(id: Int) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN, 1)
        db.update(MYDB.NOTIFICATIONS_TABLE.TABLE_NAME, cv, MYDB.NOTIFICATIONS_TABLE.COLUMN_ID + "=?", arrayOf(id.toString()))
    }

    fun markAllNoticesSeen(driveId: Int) {
        var db = writableDatabase
        var cv = ContentValues()
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN, 1)
        db.update(MYDB.NOTIFICATIONS_TABLE.TABLE_NAME, cv, MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID + "=?", arrayOf(driveId.toString()))
    }

    fun addLocalNotice(driveId: Int, type: String, text: String) {
        var db = writableDatabase
        var now = System.currentTimeMillis()
        var cv = ContentValues()
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_ID, -(now / 1000).toInt())
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID, driveId)
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_TYPE, type)
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_REF, "")
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_TEXT, text)
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_FROM_NAME, "")
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_CREATED_AT, now)
        cv.put(MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN, 0)
        db.insert(MYDB.NOTIFICATIONS_TABLE.TABLE_NAME, null, cv)
    }

    fun countUnseen(driveId: Int): Int {
        var db = readableDatabase
        var count = 0
        var cursor = db.rawQuery("SELECT COUNT(*) FROM " + MYDB.NOTIFICATIONS_TABLE.TABLE_NAME + " WHERE "
                + MYDB.NOTIFICATIONS_TABLE.COLUMN_DRIVE_ID + "=? AND " + MYDB.NOTIFICATIONS_TABLE.COLUMN_SEEN + "=0",
            arrayOf(driveId.toString()))
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun countWaiting(): Int {
        var db = readableDatabase
        var count = 0
        var cursor = db.rawQuery("SELECT COUNT(*) FROM families WHERE synced=0 OR (photo<>'' AND photo_url='')", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        cursor = db.rawQuery("SELECT COUNT(*) FROM handovers WHERE synced=0 OR (photo<>'' AND photo_url='')", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun clearAll() {
        var db = writableDatabase
        db.delete(MYDB.DRIVES_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.ITEMS_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.MEMBERS_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.FAMILIES_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.HANDOVERS_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.HANDOVER_ITEMS_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.DUPLICATES_TABLE.TABLE_NAME, null, null)
        db.delete(MYDB.NOTIFICATIONS_TABLE.TABLE_NAME, null, null)
    }

    fun countPhotos(): Int {
        var db = readableDatabase
        var count = 0
        var cursor = db.rawQuery("SELECT COUNT(*) FROM families WHERE photo<>''", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        cursor = db.rawQuery("SELECT COUNT(*) FROM handovers WHERE photo<>''", null)
        if (cursor.moveToFirst()) {
            count = count + cursor.getInt(0)
        }
        cursor.close()
        return count
    }
}
