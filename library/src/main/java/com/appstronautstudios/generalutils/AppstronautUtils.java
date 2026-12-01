package com.appstronautstudios.generalutils;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.exifinterface.media.ExifInterface;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class AppstronautUtils {

    private static final DateTimeFormatter HOUR_FMT = DateTimeFormatter.ofPattern("yyyyMMddHH").withZone(java.time.ZoneId.systemDefault());
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(java.time.ZoneId.systemDefault());
    private static final DateTimeFormatter WEEK_FMT = DateTimeFormatter.ofPattern("YYYYww").withZone(java.time.ZoneId.systemDefault());
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyyMM").withZone(java.time.ZoneId.systemDefault());
    private static final DateTimeFormatter HOUR_12_AMPM_FMT = DateTimeFormatter.ofPattern("ha").withZone(ZoneId.systemDefault());

    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    public static String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        if (model.toLowerCase().startsWith(manufacturer.toLowerCase())) {
            return capitalize(model);
        } else {
            return capitalize(manufacturer) + " " + model;
        }
    }

    public static String getVersionName(Context context) {
        String version = "0.0";
        try {
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            version = pInfo.versionName;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return version;
    }

    public static int getVersionCode(Context context) {
        int versionCode = 0;
        try {
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            versionCode = pInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return versionCode;
    }

    public static String capitalize(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        char first = s.charAt(0);
        if (Character.isUpperCase(first)) {
            return s;
        } else {
            return Character.toUpperCase(first) + s.substring(1);
        }
    }

    /**
     * Generates an array of colours using Random(). These colours are true random and can be hues
     * of black and gray and might end up with poor distinctiveness.
     *
     * @param size size of colour set to generate
     * @return int colour array
     */
    private static int[] generateRandomColourSet(int size) {
        int[] colours = new int[size];
        Random rnd = new Random();

        for (int i = 0; i < size; i++) {
            colours[i] = Color.argb(
                    255,
                    rnd.nextInt(256),
                    rnd.nextInt(256),
                    rnd.nextInt(256)
            );
        }
        return colours;
    }

    /**
     * Generates an array of colours spaced evenly using HSV hue steps.
     * Produces predictable, well-spaced colours.
     *
     * @param size size of colour set to generate
     * @return int colour array
     */
    private static int[] generateDistinctColourSet(int size) {
        int[] colours = new int[size];

        float saturation = 0.6f;
        float brightness = 0.85f;

        for (int i = 0; i < size; i++) {
            float hue = (360f / size) * i;
            colours[i] = Color.HSVToColor(new float[]{hue, saturation, brightness});
        }
        return colours;
    }

    /**
     * Generates a colour set of true random colours
     *
     * @param size size of colour set to generate
     * @return int colour array
     * @see #getColourSet(int[], int)
     */
    public static int[] getColourSet(int size) {
        return getColourSet(null, size);
    }

    /**
     * Generates a colour set prefixed by provided base colour set. Remainder is filled out
     * with true random colours
     *
     * @param baseColourSet any base colours to start the set with. Can be empty or null if unnecessary
     * @param size          size of colour set to generate
     * @return int colour array
     * @see #getColourSet(int[], int, boolean)
     */
    public static int[] getColourSet(int[] baseColourSet, int size) {
        return getColourSet(baseColourSet, size, false);
    }

    /**
     * Generates a colour set prefixed by provided base colour set. Can fill out the remainder with
     * either true random colours or HSV hue step colours.
     *
     * @param baseColourSet   any base colours to start the set with. Can be empty or null if unnecessary
     * @param size            size of colour set to generate
     * @param distinctColours if true, generate evenly spaced colours;
     *                        otherwise generate random colours.
     * @return int colour array
     */
    public static int[] getColourSet(int[] baseColourSet, int size, boolean distinctColours) {
        int[] result = new int[size];

        // Copy all base colours needed from provided set (if present)
        int baseCount;
        if (baseColourSet != null) {
            baseCount = Math.min(baseColourSet.length, size);
        } else {
            baseCount = 0;
        }
        if (baseCount > 0) {
            System.arraycopy(baseColourSet, 0, result, 0, baseCount);
        }

        // Generate remaining colours (if necessary) and then copy them into the result set
        int remaining = size - baseCount;
        if (remaining > 0) {
            int[] generated;
            if (distinctColours) {
                generated = generateDistinctColourSet(remaining);
            } else {
                generated = generateRandomColourSet(remaining);
            }
            System.arraycopy(generated, 0, result, baseCount, remaining);
        }

        return result;
    }

    /**
     * Generates bucket {@link Date} values for chart X-axes from {@code startTimestamp} to
     * {@code endTimestamp} using {@code timeScale}. Note this uses local time calendars for
     * calculations NOT UTC.
     *
     * @param startTimestamp range start in milliseconds
     * @param endTimestamp   range end in milliseconds
     * @param timeScale      bucket interval; defaults to {@link Timescale#DAY} when {@code null}
     * @param fake           if {@code true}, returns 12 monthly dates in 2019
     * @return ordered list of bucket {@link Date} values
     */
    public static ArrayList<Date> setupNewXVals(long startTimestamp, long endTimestamp, Timescale timeScale, boolean fake) {
        ArrayList<Date> xValsRet = new ArrayList<>();

        if (fake) {
            Calendar cal = Calendar.getInstance();
            cal.set(2019, Calendar.JANUARY, 1, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);

            for (int i = 0; i < 12; i++) {
                Calendar temp = (Calendar) cal.clone();
                temp.set(Calendar.MONTH, i);
                xValsRet.add(temp.getTime());
            }
            return xValsRet;
        }

        Timescale scale = (timeScale != null) ? timeScale : Timescale.DAY;
        Calendar current = alignToBucketStart(startTimestamp, scale);
        long endMillis = getEndOfDayMillis(endTimestamp);
        while (current.getTimeInMillis() <= endMillis) {
            xValsRet.add(current.getTime());
            current.add(scale.getCalendarField(), 1);
        }

        return xValsRet;
    }

    public static boolean isInTimeWindow(long target, long windowStart, long windowEnd) {
        return target >= windowStart && target <= windowEnd;
    }

    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) return false;

        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    public static Date utcDateToLocalMidnight(long utcTimestamp) {
        // Step 1: Interpret the UTC timestamp as a UTC calendar
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(utcTimestamp);

        int year = utcCal.get(Calendar.YEAR);
        int month = utcCal.get(Calendar.MONTH); // zero-based
        int day = utcCal.get(Calendar.DAY_OF_MONTH);

        // Step 2: Create a local calendar at 00:00:00 on that same date
        Calendar localCal = Calendar.getInstance(); // local time zone
        localCal.set(Calendar.YEAR, year);
        localCal.set(Calendar.MONTH, month);
        localCal.set(Calendar.DAY_OF_MONTH, day);
        localCal.set(Calendar.HOUR_OF_DAY, 0);
        localCal.set(Calendar.MINUTE, 0);
        localCal.set(Calendar.SECOND, 0);
        localCal.set(Calendar.MILLISECOND, 0);

        return localCal.getTime();
    }

    public static Date shiftUTCToLocalDatePreservingAllCalendarComponents(long utcTimestamp) {
        // Step 1: Interpret the UTC timestamp as a UTC calendar
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(utcTimestamp);

        int year = utcCal.get(Calendar.YEAR);
        int month = utcCal.get(Calendar.MONTH); // zero-based
        int day = utcCal.get(Calendar.DAY_OF_MONTH);

        // Step 2: Create a local calendar at 00:00:00 on that same date
        Calendar localCal = Calendar.getInstance(); // local time zone
        localCal.set(Calendar.YEAR, year);
        localCal.set(Calendar.MONTH, month);
        localCal.set(Calendar.DAY_OF_MONTH, day);
        localCal.set(Calendar.HOUR_OF_DAY, 0);
        localCal.set(Calendar.MINUTE, 0);
        localCal.set(Calendar.SECOND, 0);
        localCal.set(Calendar.MILLISECOND, 0);

        return localCal.getTime();
    }

    /**
     * Converts a local Date to UTC millis, keeping the same day/month/year.
     * Useful for MaterialDatePicker which expects UTC 00:00:00.
     */
    public static long localDateToUTC(Date localDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(localDate);

        // Set time to start of day in local timezone
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // Convert to UTC millis
        return cal.getTimeInMillis() - cal.getTimeZone().getOffset(cal.getTimeInMillis());
    }

    public static Date startOfDate(Date date) {
        Calendar calendar = Calendar.getInstance(); // local time zone
        calendar.setTime(date);

        // Set time fields to zero
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTime();
    }

    public static Date endOfDate(Date date) {
        Calendar calendar = Calendar.getInstance(); // local time zone
        calendar.setTime(date);

        // Set to the end of the day
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        return calendar.getTime();
    }

    public static long endOfDateTimestamp(long dateMs) {
        return java.time.Instant.ofEpochMilli(dateMs)
                .atZone(java.time.ZoneId.systemDefault())
                .with(java.time.LocalTime.MAX)
                .toInstant()
                .toEpochMilli();
    }

    public static String timestampToCsvDate(long timestamp) {
        Date date = new Date(timestamp);
        String outDate = null;
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            outDate = fmtOut.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return outDate;
    }

    public static boolean is24hrDevice(Context context) {
        return android.text.format.DateFormat.is24HourFormat(context);
    }

    public static String timestampToSimpleDate(long timestamp) {
        Date date = new Date(timestamp);
        String outDate = null;
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
            outDate = fmtOut.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return outDate;
    }

    public static String timestampToReadableDateString(long timeStamp) {
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return fmtOut.format(new Date(timeStamp));
        } catch (Exception e) {
            return "";
        }
    }

    public static String timestampToReadableTime12hr(long timeStamp) {
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("h:mm a", Locale.getDefault());
            return fmtOut.format(new Date(timeStamp));
        } catch (Exception e) {
            return "";
        }
    }

    public static String timestampToReadableTime24hr(long timeStamp) {
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return fmtOut.format(new Date(timeStamp));
        } catch (Exception e) {
            return "";
        }
    }

    public static String timestampToReadableTimeAuto(Context context, long timeStamp) {
        return timestampToReadableTimeManual(timeStamp, is24hrDevice(context));
    }

    public static String timestampToReadableTimeManual(long timestamp, boolean is24hr) {
        if (is24hr) {
            return timestampToReadableTime24hr(timestamp);
        } else {
            return timestampToReadableTime12hr(timestamp);
        }
    }

    public static String timestampToKeyString(long timeStamp, Timescale timescale) {
        Instant instant = Instant.ofEpochMilli(timeStamp);
        Timescale scale = (timescale != null) ? timescale : Timescale.DAY;

        switch (scale) {
            case HOUR:
                return HOUR_FMT.format(instant);
            case WEEK:
                return WEEK_FMT.format(instant);
            case MONTH:
                return MONTH_FMT.format(instant);
            case DAY:
            default:
                return DAY_FMT.format(instant);
        }
    }

    public static long dateKeyStringToTimestamp(String keyedDate, Timescale timescale) {
        Timescale scale = (timescale != null) ? timescale : Timescale.DAY;

        switch (scale) {
            case HOUR:
                return LocalDateTime.parse(keyedDate, HOUR_FMT)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();

            case WEEK:
                // Appends day of week (1 = Monday) so LocalDate can resolve the full date from "YYYYww"
                return LocalDate.parse(keyedDate + "1",
                                new DateTimeFormatterBuilder()
                                        .append(WEEK_FMT)
                                        .appendValue(ChronoField.DAY_OF_WEEK, 1)
                                        .toFormatter())
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();

            case MONTH:
                return YearMonth.parse(keyedDate, MONTH_FMT)
                        .atDay(1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();

            case DAY:
            default:
                return LocalDate.parse(keyedDate, DAY_FMT)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();
        }
    }

    public static Date dateKeyStringToDateObject(String keyedDate, Timescale timescale) {
        return new Date(dateKeyStringToTimestamp(keyedDate, timescale));
    }

    public static Date csvDateToDateObject(String dateString) {
        Date outDate = null;
        try {
            SimpleDateFormat fmtOut = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            outDate = fmtOut.parse(dateString);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return outDate;
    }

    public static String sanitizeStringForCSV(String input) {
        return input
                .replace("\"", "")
                .replace("\'", "")
                .replace("\\", "");
    }

    public static byte[] getBytes(File file) throws IOException {
        byte[] bytes = new byte[(int) file.length()];
        BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
        DataInputStream dis = new DataInputStream(bis);
        dis.readFully(bytes);
        return bytes;
    }

    public static String getMimeType(Context context, Uri uri) {
        String mimeType = null;

        // Try using ContentResolver first
        if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            ContentResolver contentResolver = context.getContentResolver();
            mimeType = contentResolver.getType(uri);
        }

        // Fallback to file extension
        if (mimeType == null) {
            mimeType = getMimeType(uri.toString());
        }

        return mimeType;
    }

    public static String getMimeType(String url) {
        // https://stackoverflow.com/a/8591230/740474
        String type = null;
        String extension = MimeTypeMap.getFileExtensionFromUrl(url);
        if (extension != null) {
            type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        }
        return type;
    }

    public static long getDaysSinceInstall(Context context) {
        long installTs = System.currentTimeMillis();
        PackageManager packMan = context.getPackageManager();
        try {
            PackageInfo pkgInfo = packMan.getPackageInfo(context.getPackageName(), 0);
            installTs = pkgInfo.firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - installTs);
    }

    public static long getHoursSinceInstall(Context context) {
        long installTs = System.currentTimeMillis();
        PackageManager packMan = context.getPackageManager();
        try {
            PackageInfo pkgInfo = packMan.getPackageInfo(context.getPackageName(), 0);
            installTs = pkgInfo.firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return TimeUnit.MILLISECONDS.toHours(System.currentTimeMillis() - installTs);
    }

    /**
     * A string joined by the provided separator with duplicates removed. This function will also
     * delete any instances of the provided separator in the collection before joining. Order is
     * preserved. If the separator is null, it defaults to an empty string.
     *
     * @param collection collection of strings to join
     * @param separator  separator to join with
     * @return joined string, or empty string if collection is null/empty
     */
    public static String safeJoin(Collection<String> collection, String separator) {
        if (collection == null || collection.isEmpty()) {
            return "";
        }

        // Treat null separator as an empty string to prevent crashes
        String safeSeparator = (separator == null) ? "" : separator;

        Set<String> safeSet = new LinkedHashSet<>();
        for (String setItem : collection) {
            // Skip null elements or treat them as empty strings
            if (setItem == null) continue;

            // Remove the separator from the string itself to prevent "phantom" separators
            String safeSetItem = safeSeparator.isEmpty() ? setItem : setItem.replace(safeSeparator, "");
            safeSet.add(safeSetItem);
        }

        return String.join(safeSeparator, safeSet);
    }

    public static void showSimpleAlert(Activity activity, String title, String message) {
        showSimpleAlert(activity, title, message, activity.getString(R.string.ok));
    }

    public static void showSimpleAlert(Activity activity, String title, String message, String okButtonText) {
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(okButtonText, null)
                .show();
    }

    public static int getRotationDegrees(int exifOrientation) {
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return 90;
            case ExifInterface.ORIENTATION_ROTATE_180:
                return 180;
            case ExifInterface.ORIENTATION_ROTATE_270:
                return 270;
            default:
                return 0;
        }
    }

    /**
     * Compresses an image file scaled down to a maximum width/height of 720 and a jpeg quality of
     * 70. Saves in place.
     *
     * @param imageFile the image file to compress
     * @see #compressImageFile(File, int, int)
     */
    public static void compressImageFile(File imageFile) {
        compressImageFile(imageFile, 720, 70);
    }

    /**
     * Compresses an image file scaled down to provided maximum width/height and jpeg quality.
     * Saves in place.
     *
     * @param imageFile    the image file to compress
     * @param maxDimension the maximum width/height dimension to scale down to
     * @param jpegQuality  the jpeg quality to provide to the bitmap compressor
     */
    public static void compressImageFile(File imageFile, int maxDimension, int jpegQuality) {
        if (imageFile == null || !imageFile.exists()) {
            Log.e("ImageCompression", "File does not exist.");
            return;
        }

        Bitmap bitmap = null;
        Bitmap rotatedBitmap = null;
        FileOutputStream fos = null;

        try {
            // Get original dimensions without loading full image
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            int originalWidth = options.outWidth;
            int originalHeight = options.outHeight;

            // Calculate downsampling factor
            float sampleSize = 1;
//            while ((originalWidth / sampleSize > MAX_DIMENSION) || (originalHeight / sampleSize > MAX_DIMENSION)) {
//                sampleSize *= 2;
//            }
            if ((originalWidth > maxDimension) || (originalHeight > maxDimension)) {
                int largestDimension = Math.max(originalWidth, originalHeight);
                sampleSize = (float) largestDimension / (float) maxDimension;
            }
//            // Load scaled bitmap
//            options.inSampleSize = sampleSize;
//            options.inJustDecodeBounds = false;
            bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), null);

            if (sampleSize > 1) {
                bitmap = Bitmap.createScaledBitmap(bitmap, Math.round(originalWidth / sampleSize), Math.round(originalHeight / sampleSize), true);
            }
            // Read EXIF orientation
            ExifInterface exif = new ExifInterface(imageFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationDegrees = getRotationDegrees(orientation);

            // Rotate if necessary
            if (rotationDegrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotationDegrees);
                rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            } else {
                rotatedBitmap = bitmap;
            }

            // Write to the same file
            fos = new FileOutputStream(imageFile);
            if (sampleSize > 1) {
                // no downsampling performed so assume no compression. We still want to be able to
                // run this function to make sure EXIF rotation is applied to the image to preserve
                // it for future uploads/zips etc. Lossless
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, fos);
            } else {
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            }

            fos.flush();

            Log.d("ImageCompression", "Compressed and saved: " + imageFile.getAbsolutePath());
        } catch (IOException e) {
            Log.e("ImageCompression", "Error compressing image", e);
        } finally {
            try {
                if (fos != null) fos.close();
            } catch (IOException ignored) {
            }

            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            if (rotatedBitmap != null && rotatedBitmap != bitmap && !rotatedBitmap.isRecycled())
                rotatedBitmap.recycle();
        }
    }

    public static void spoofOnResume(Activity activity) {
        // https://stackoverflow.com/a/15951960/740474
        Intent intent = new Intent(activity, activity.getClass());
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
    }

    public static String sanitizeStringForFirebase(String input) {
        // sanitize illegal key characters
        String sanitizedString = input;
        sanitizedString = sanitizedString.replace(".", "");
        sanitizedString = sanitizedString.replace("$", "");
        sanitizedString = sanitizedString.replace("[", "");
        sanitizedString = sanitizedString.replace("]", "");
        sanitizedString = sanitizedString.replace("#", "");
        sanitizedString = sanitizedString.replace("/", "");
        // don't let them mess with the json structure
        sanitizedString = sanitizedString.replace("{", "");
        sanitizedString = sanitizedString.replace("}", "");
        // remove useless characters
        sanitizedString = sanitizedString.replace("\"", "");
        sanitizedString = sanitizedString.replace("\'", "");
        sanitizedString = sanitizedString.trim();

        return sanitizedString;
    }

    public static String getSystemLocale(Context context) {
        try {
            final TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            final String simCountry = tm.getSimCountryIso();
            if (simCountry != null && simCountry.length() == 2) { // SIM country code is available
                return simCountry.toLowerCase(Locale.US);
            } else if (tm.getPhoneType() != TelephonyManager.PHONE_TYPE_CDMA) { // device is not 3G (would be unreliable)
                String networkCountry = tm.getNetworkCountryIso();
                if (networkCountry != null && networkCountry.length() == 2) { // network country code is available
                    return networkCountry.toLowerCase(Locale.US);
                } else {
                    return "non-CDMA fail";
                }
            } else {
                return "network & sim both fail";
            }
        } catch (Exception e) {
            return e.getClass().getCanonicalName();
        }
    }

    public static Bitmap viewToBitmap(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }

    public static Bitmap getBitmapFromView(View view) {
        // define a bitmap with the same size as the view
        Bitmap returnedBitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_4444);
        // bind a canvas to it
        Canvas canvas = new Canvas(returnedBitmap);
        // set background
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null) {
            // has background drawable, then draw it on the canvas
            bgDrawable.draw(canvas);
        } else {
            // does not have background drawable, then draw white background on the canvas
            canvas.drawColor(Color.TRANSPARENT);
        }
        // draw the view on the canvas
        view.draw(canvas);
        // return the bitmap
        return returnedBitmap;
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed) {
        return getNumberString(number, decimalPlaces, signed, false);
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed, boolean forcedZero) {
        return getNumberString(number, decimalPlaces, signed, forcedZero, null, false, null);
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed, String suffix) {
        return getNumberString(number, decimalPlaces, signed, false, suffix, false, null);
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed, String suffix, String nanOverride) {
        return getNumberString(number, decimalPlaces, signed, false, suffix, false, nanOverride);
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed, String suffix, boolean showChangeSymbol, String nanOverride) {
        return getNumberString(number, decimalPlaces, signed, false, suffix, showChangeSymbol, nanOverride);
    }

    public static String getNumberString(double number, int decimalPlaces, boolean signed, boolean forcedZero, String suffix, boolean showChangeSymbol, String nanOverride) {
        DecimalFormat myFormatter = getDecimalFormat(decimalPlaces, forcedZero);

        if (Double.isNaN(number)) {
            return (nanOverride != null) ? nanOverride : myFormatter.getDecimalFormatSymbols().getNaN();
        }

        if (Double.compare(number, -0.0) == 0) {
            number = 0.0;
        }

        String result = myFormatter.format(number);

        if (signed) {
            if (number > 0) {
                result = "+" + result;
            } else if (number < 0) {
                // number is negative, result already has "-"
                // nothing to add
            } else {
                // number == 0
                result = "+" + result;
            }
        }

        String validSuffix = (suffix != null) ? suffix : "";
        if (showChangeSymbol) {
            return result + validSuffix + symbolForDeltaValue(number);
        }
        return result + validSuffix;
    }

    public static @NonNull DecimalFormat getDecimalFormat(int decimalPlaces, boolean forcedZero) {
        DecimalFormatSymbols DFS = new DecimalFormatSymbols();
        DFS.setDecimalSeparator('.');

        // Build pattern dynamically
        StringBuilder pattern = new StringBuilder("#");
        if (decimalPlaces > 0) {
            pattern.append(".");
            for (int i = 0; i < decimalPlaces; i++) {
                // # would indicate optional zero. E.g. 1.2 with 3 decimal places would
                // be 1.200 with forced zero and 1.2 with optional zero
                if (forcedZero) {
                    pattern.append("0");
                } else {
                    pattern.append("#");
                }
            }
        }

        DecimalFormat myFormatter = new DecimalFormat(pattern.toString());
        myFormatter.setDecimalFormatSymbols(DFS);
        return myFormatter;
    }

    public static int getColorFromAttr(Context context, int attr) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context.getTheme(); // Or context.getTheme()

        // Resolve the attribute into the typedValue
        if (theme.resolveAttribute(attr, typedValue, true)) {
            // If the attribute is a color, it's stored in typedValue.data
            return typedValue.data;
        }

        // Fallback if the attribute isn't found
        return Color.TRANSPARENT;
    }

    public static boolean isActivityUsable(Activity act) {
        return act != null &&
                !act.isFinishing() &&
                !act.isDestroyed();
    }

    public static void removeAllTextChangedListeners(EditText editText) {
        Editable text = editText.getText();
        if (text != null) {
            // Find all TextWatcher spans currently attached to the Editable text buffer
            TextWatcher[] watchers = text.getSpans(0, text.length(), TextWatcher.class);

            if (watchers != null) {
                for (TextWatcher watcher : watchers) {
                    editText.removeTextChangedListener(watcher);
                }
            }
        }
    }

    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    public static float calculatePercentageOfTotal(int fractionCount, int totalCount) {
        float percentage;
        if (totalCount > 0) {
            percentage = ((float) fractionCount / (float) totalCount) * 100.0f;
        } else {
            percentage = 0;
        }
        return percentage;
    }

    public static double calculatePercentageChange(float prevDelta, float currentDelta) {
        if (Float.compare(prevDelta, currentDelta) == 0) {
            return 0.0;
        } else if (prevDelta > 0) {
            return ((currentDelta - prevDelta) / prevDelta) * 100.0;
        } else {
            return Double.NaN;
        }
    }

    public static double calculatePercentageChange(double prevDelta, double currentDelta) {
        // Uses Double.compare instead of Float.compare
        if (Double.compare(prevDelta, currentDelta) == 0) {
            return 0.0;
        } else if (prevDelta > 0) {
            return ((currentDelta - prevDelta) / prevDelta) * 100.0;
        } else {
            return Double.NaN;
        }
    }

    public static Date parseAnyAcceptableDateFormatFromString(String dateStringRaw) {
        if (dateStringRaw == null) return null;

        // Handle CSV quoted or padding strings
        String dateString = dateStringRaw.trim();
        if (dateString.startsWith("\"") && dateString.endsWith("\"") && dateString.length() >= 2) {
            dateString = dateString.substring(1, dateString.length() - 1);
        }

        // Try parsing as epoch timestamp
        try {
            long epoch = Long.parseLong(dateString);
            // Heuristic: assume milliseconds if it's longer than 10 digits
            if (dateString.length() > 10) {
                return new Date(epoch);
            } else {
                return new Date(epoch * 1000); // Convert seconds to milliseconds
            }
        } catch (NumberFormatException ignored) {
        }

        // Set up candidate formats
        String[] formats = new String[]{
                "yyyy-MM-dd HH:mm",            // no seconds
                "yyyy-MM-dd HH:mm:ss Z",       // timezone as +0000
                "yyyy-MM-dd HH:mm:ssZZZZZ",    // timezone as +00:00
                "yyyy-MM-dd HH:mm:ss 'Z'",     // literal Z
                "yyyy-MM-dd HH:mm:ss.SSS Z",   // with millis + offset
                "yyyy-MM-dd HH:mm:ss.SSSZZZZZ" // with millis + colon offset
        };

        // Try parsing as formatted date
        for (String fmt : formats) {
            for (TimeZone tz : new TimeZone[]{
                    TimeZone.getDefault(),
                    TimeZone.getTimeZone("UTC")
            }) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(fmt, Locale.US);
                    sdf.setTimeZone(tz);
                    sdf.setLenient(false);
                    Date d = sdf.parse(dateString);
                    if (d != null) {
                        return d;
                    }
                } catch (ParseException ignored) {
                }
            }
        }

        // Fallback
        return null;
    }

    /**
     * Aligns a timestamp to the start of its timescale bucket.
     *
     * @param timestamp source timestamp in milliseconds
     * @param scale     timescale bucket to align with
     * @return {@link Calendar} at the start of the bucket (e.g., 00:00:00.000 on day 1 for MONTH)
     */
    public static Calendar alignToBucketStart(long timestamp, Timescale scale) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        if (scale != Timescale.HOUR) {
            cal.set(Calendar.HOUR_OF_DAY, 0);
        }
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (scale == Timescale.WEEK) {
            cal.setFirstDayOfWeek(cal.getFirstDayOfWeek());
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        } else if (scale == Timescale.MONTH) {
            cal.set(Calendar.DAY_OF_MONTH, 1);
        }

        return cal;
    }

    public static HashMap<String, Integer> generateDayBuckets(long startDateMs, long endDateMs) {
        HashMap<String, Integer> dateMap = new HashMap<>();

        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate current = Instant.ofEpochMilli(startDateMs).atZone(zoneId).toLocalDate();
        LocalDate end = Instant.ofEpochMilli(endDateMs).atZone(zoneId).toLocalDate();

        while (!current.isAfter(end)) {
            long dayStartMs = current.atStartOfDay(zoneId).toInstant().toEpochMilli();
            dateMap.put(timestampToKeyString(dayStartMs, Timescale.DAY), 0);
            current = current.plusDays(1);
        }

        return dateMap;
    }

    public static java.time.DayOfWeek getFirstDayOfWeekJavaTime() {
        Locale currentLocale = Locale.getDefault(Locale.Category.FORMAT);
        return java.time.temporal.WeekFields.of(currentLocale).getFirstDayOfWeek();
    }

    public static long getStartOfDayTimestamp(long currentMs) {
        ZonedDateTime zdt = Instant.ofEpochMilli(currentMs).atZone(ZoneId.systemDefault());
        ZonedDateTime startOfDay = zdt.with(LocalTime.MIN);
        return startOfDay.toInstant().toEpochMilli();
    }

    public static long getEndOfDayMillis(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    public static long getStartOfWeekTimestamp(long currentMs) {
        ZonedDateTime zdt = Instant.ofEpochMilli(currentMs).atZone(ZoneId.systemDefault());
        WeekFields weekFields = WeekFields.of(Locale.getDefault(Locale.Category.FORMAT));
        ZonedDateTime startOfWeek = zdt.with(weekFields.dayOfWeek(), 1)
                .with(LocalTime.MIN);
        return startOfWeek.toInstant().toEpochMilli();
    }

    public static long getEndOfWeekTimestamp(long currentMs) {
        ZonedDateTime zdt = Instant.ofEpochMilli(currentMs).atZone(ZoneId.systemDefault());
        WeekFields weekFields = WeekFields.of(Locale.getDefault(Locale.Category.FORMAT));
        ZonedDateTime endOfWeek = zdt.with(weekFields.dayOfWeek(), 7)
                .with(LocalTime.MAX);
        return endOfWeek.toInstant().toEpochMilli();
    }

    public static long addWeeksToTimestamp(long timestamp, int weeksToMove) {
        ZonedDateTime currentEnd = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
        ZonedDateTime movedDate = currentEnd.plusWeeks(weeksToMove);
        return movedDate.toInstant().toEpochMilli();
    }

    public static String hourOfDay(Date date) {
        return hourOfDay(date.getTime());
    }

    public static String hourOfDay(long date) {
        return HOUR_12_AMPM_FMT.format(Instant.ofEpochMilli(date));
    }

    public static String symbolForDeltaValue(double value) {
        if (Double.isNaN(value)) {
            return "↔";
        }

        if (Double.compare(value, 0.0) == 0 || Double.compare(value, -0.0) == 0) {
            return "↔";
        } else if (value > 0) {
            return "↑";
        } else {
            return "↓";
        }
    }

    public static void configureTranslatableDropdown(
            Context ctx,
            AutoCompleteTextView atv,
            List<String> labels,
            AdapterView.OnItemClickListener listener) {
        configureTranslatableDropdown(ctx, atv, labels, 0, listener);
    }

    public static void configureTranslatableDropdown(
            Context ctx,
            AutoCompleteTextView atv,
            List<String> labels,
            int defaultSelection,
            AdapterView.OnItemClickListener listener) {
        configureTranslatableDropdown(ctx, atv, labels, defaultSelection, false, listener);
    }

    public static void configureTranslatableDropdown(
            Context ctx,
            AutoCompleteTextView atv,
            List<String> labels,
            int defaultSelection,
            boolean triggerDefaultSelection,
            AdapterView.OnItemClickListener listener) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                ctx,
                android.R.layout.simple_list_item_1,
                labels
        );
        int safeSelection = Math.min(Math.max(defaultSelection, 0), labels.size() - 1);
        atv.setText(labels.get(safeSelection), false);
        atv.setAdapter(adapter);
        atv.setOnItemClickListener(listener);
        if (triggerDefaultSelection && listener != null) {
            listener.onItemClick(null, atv, safeSelection, safeSelection);
        }
    }

    public static void copyFile(File fromFile, File toFile) throws IOException {
        try (
                FileInputStream fis = new FileInputStream(fromFile);
                FileOutputStream fos = new FileOutputStream(toFile);
                FileChannel inChannel = fis.getChannel();
                FileChannel outChannel = fos.getChannel()
        ) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }

    public static File copyUriToFile(Context context, Uri uri, File destFile) throws IOException {
        try (
                InputStream inputStream = context.getContentResolver().openInputStream(uri);
                OutputStream outputStream = new FileOutputStream(destFile)
        ) {
            if (inputStream == null) {
                throw new FileNotFoundException("Unable to open input stream for URI: " + uri);
            }
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
        }
        return destFile;
    }

    public static Bitmap loadBitmapFromUri(Context context, Uri uri) throws IOException {
        try (ParcelFileDescriptor parcelFileDescriptor = context.getContentResolver().openFileDescriptor(uri, "r")) {
            if (parcelFileDescriptor == null) {
                throw new IOException("Unable to open file descriptor for URI: " + uri);
            }
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            return BitmapFactory.decodeFileDescriptor(fileDescriptor);
        }
    }
}
