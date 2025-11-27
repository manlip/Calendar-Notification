import { useMemo } from 'react';
import { Reminder, Holiday } from '../types';
import './Calendar.css';

interface CalendarProps {
  currentDate: Date;
  reminders: Reminder[];
  holidays: Holiday[];
  onPrevMonth: () => void;
  onNextMonth: () => void;
  onAddReminder: (date: string) => void;
  onDayDoubleClick: (date: string) => void;
}

const WEEKDAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];

function Calendar({ 
  currentDate, 
  reminders, 
  holidays, 
  onPrevMonth, 
  onNextMonth,
  onAddReminder,
  onDayDoubleClick
}: CalendarProps) {
  const year = currentDate.getFullYear();
  const month = currentDate.getMonth();

  const today = useMemo(() => {
    const t = new Date();
    t.setHours(0, 0, 0, 0);
    return t;
  }, []);

  const maxDate = useMemo(() => {
    const max = new Date(today);
    max.setFullYear(max.getFullYear() + 1);
    return max;
  }, [today]);

  const canGoPrev = useMemo(() => {
    const prevMonthEnd = new Date(year, month, 0);
    return prevMonthEnd >= today;
  }, [year, month, today]);

  const canGoNext = useMemo(() => {
    const nextMonthStart = new Date(year, month + 1, 1);
    return nextMonthStart <= maxDate;
  }, [year, month, maxDate]);

  const calendarDays = useMemo(() => {
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    const daysInMonth = lastDay.getDate();
    
    let startDay = firstDay.getDay() - 1;
    if (startDay < 0) startDay = 6;

    const days: { day: number | null; dayOfWeek: number }[] = [];
    
    for (let i = 0; i < startDay; i++) {
      days.push({ day: null, dayOfWeek: i });
    }
    
    for (let day = 1; day <= daysInMonth; day++) {
      const date = new Date(year, month, day);
      let dayOfWeek = date.getDay() - 1;
      if (dayOfWeek < 0) dayOfWeek = 6;
      days.push({ day, dayOfWeek });
    }

    return days;
  }, [year, month]);

  const formatDateString = (day: number): string => {
    const m = String(month + 1).padStart(2, '0');
    const d = String(day).padStart(2, '0');
    return `${year}-${m}-${d}`;
  };

  const getHolidayForDay = (day: number): Holiday | undefined => {
    const dateStr = formatDateString(day);
    return holidays.find(h => h.date === dateStr);
  };

  const getRemindersForDay = (day: number): Reminder[] => {
    const dateStr = formatDateString(day);
    return reminders
      .filter(r => r.date === dateStr)
      .sort((a, b) => a.time.localeCompare(b.time));
  };

  const isToday = (day: number): boolean => {
    return day === today.getDate() && 
           month === today.getMonth() && 
           year === today.getFullYear();
  };

  const isWeekend = (dayOfWeek: number): boolean => {
    return dayOfWeek === 5 || dayOfWeek === 6;
  };

  const isOutOfRange = (day: number): boolean => {
    const date = new Date(year, month, day);
    date.setHours(0, 0, 0, 0);
    return date < today || date > maxDate;
  };

  const handlePrevMonth = () => {
    if (canGoPrev) onPrevMonth();
  };

  const handleNextMonth = () => {
    if (canGoNext) onNextMonth();
  };

  const formatTime = (time: string): string => {
    return time.substring(0, 5);
  };

  const handleAddClick = (day: number, e: React.MouseEvent) => {
    e.stopPropagation();
    onAddReminder(formatDateString(day));
  };

  const handleDayDoubleClick = (day: number) => {
    onDayDoubleClick(formatDateString(day));
  };

  return (
    <div className="calendar">
      <div className="calendar-header">
        <button 
          className={`btn btn-outline-light btn-sm ${!canGoPrev ? 'disabled' : ''}`} 
          onClick={handlePrevMonth}
          disabled={!canGoPrev}
        >
          ◀
        </button>
        <h3 className="calendar-title">
          {MONTHS[month]} {year}
        </h3>
        <button 
          className={`btn btn-outline-light btn-sm ${!canGoNext ? 'disabled' : ''}`} 
          onClick={handleNextMonth}
          disabled={!canGoNext}
        >
          ▶
        </button>
      </div>

      <div className="calendar-weekdays">
        {WEEKDAYS.map((day, index) => (
          <div 
            key={day} 
            className={`calendar-weekday ${index >= 5 ? 'weekend' : ''}`}
          >
            {day}
          </div>
        ))}
      </div>

      <div className="calendar-grid">
        {calendarDays.map((item, index) => {
          if (item.day === null) {
            return (
              <div 
                key={`empty-${index}`} 
                className={`calendar-day empty ${isWeekend(item.dayOfWeek) ? 'weekend' : ''}`} 
              />
            );
          }

          const day = item.day;
          const outOfRange = isOutOfRange(day);
          const holiday = !outOfRange ? getHolidayForDay(day) : undefined;
          const dayReminders = !outOfRange ? getRemindersForDay(day) : [];
          const todayClass = isToday(day) ? 'today' : '';
          const holidayClass = holiday ? 'has-holiday' : '';
          const weekendClass = isWeekend(item.dayOfWeek) ? 'weekend' : '';
          const disabledClass = outOfRange ? 'disabled-day' : '';

          return (
            <div 
              key={day} 
              className={`calendar-day ${todayClass} ${holidayClass} ${weekendClass} ${disabledClass}`}
              onDoubleClick={() => !outOfRange && handleDayDoubleClick(day)}
              title={!outOfRange ? 'Double-click to view reminders' : ''}
            >
              <div className="day-header">
                {holiday && !outOfRange && (
                  <span className="holiday-name" title={holiday.localName}>
                    {holiday.localName}
                  </span>
                )}
                <span className={`day-number ${holiday && !outOfRange ? 'with-holiday' : ''}`}>
                  {day}
                </span>
              </div>

              {!outOfRange && dayReminders.length > 0 && (
                <div className="day-reminders-container">
                  <div className="day-reminders">
                    {dayReminders.map(reminder => (
                      <div 
                        key={reminder.id} 
                        className="day-reminder"
                        title={`${formatTime(reminder.time)} - ${reminder.note}`}
                      >
                        <span className="reminder-time">{formatTime(reminder.time)}</span>
                        <span className="reminder-note">{reminder.note}</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Add reminder button - appears on hover */}
              {!outOfRange && (
                <button 
                  className="add-reminder-btn"
                  onClick={(e) => handleAddClick(day, e)}
                  title="Add reminder"
                >
                  +
                </button>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default Calendar;
