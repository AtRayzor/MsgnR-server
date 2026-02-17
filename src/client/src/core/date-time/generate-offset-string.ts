export function generateOffsetString(inputMs: number){
    const offsetSec = ( Date.now() - inputMs) / 1000;

    if(offsetSec < 60){
        return `${offsetSec} sec`
    }

    const offsetMin = offsetSec / 60;

    if(offsetMin < 60){
        return `${Math.round(offsetMin)} min`
    }

    const offsetHours =  offsetMin / 60;


    if(offsetHours <= 24){
        const hourOrHours = offsetHours >= 1.5 ? 'hours' : 'hour';
        return `${offsetHours} ${hourOrHours}`;
    }

    const offsetDays = offsetHours / 24;

    if(offsetDays <= 1) {
        const dayOrDays = offsetDays >= 1.5 ? 'days' : 'day';

        return `${offsetDays} ${dayOrDays}`
    }

    const date= new Date(inputMs);
    const month = (() => {
        const numericMonth = date.getMonth();
        switch (numericMonth){
            case 1:
                return "Jan";
            case 2:
                return "Feb";
            case 3:
                return "Mar";
            case 4:
                return "Apr";
            case 5:
                return "May";
            case 6:
                return "Jun";
            case 7:
                return "Jul";
            case 8:
                return "Aug";
            case 9:
                return "Sep";
            case 10:
                return "Oct";
            case 11:
                return "Nov";
            case 12:
                return "Dec";
            default:
                throw Error("Invalid month.")
        }
    })();
    const day = date.getDate();

    return `${month} ${day}`
}