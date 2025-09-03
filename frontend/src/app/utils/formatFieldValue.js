function formatDate(inputDate) {
    const date = new Date(inputDate);

    // Check if the date is valid
    if (isNaN(date.getTime())) {
        return "Invalid Date";
    }

    // Extract the day, month, and year
    const day = date.getDate();
    const month = date.toLocaleString('default', { month: 'short' });
    const year = date.getFullYear();

    // Format the date as "15-Jan-2025"
    return `${day}-${month}-${year}`;
}

function isDateString(value) {
    // Check if the value is a string and matches a date-like pattern
    if (typeof value !== 'string') return false;

    // Regex to match ISO 8601 date strings (e.g., 2025-01-15T18:00:00.000+00:00 or 2025-01-01)
    const dateRegex = /^\d{4}-\d{2}-\d{2}(T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:\d{2}))?$/;
    return dateRegex.test(value);
}

export function formatFieldValue(val) {
    // console.log("Input value:", val);

    if (val == null || val === '') {
        return "N/A";
    }

    if (isDateString(val)) {
        return formatDate(val);
    }


    return val;
}