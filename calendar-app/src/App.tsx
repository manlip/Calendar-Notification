import { useState, useEffect, useMemo } from 'react';
import { Container, Row, Col, Spinner, Alert, Card } from 'react-bootstrap';
import { Calendar, ReminderForm, DayRemindersModal } from './components';
import { getReminders, getHolidays, createReminder, updateReminder, deleteReminder } from './api';
import { Reminder, Holiday, ReminderRequest } from './types';
import './App.css';

function App() {
  const [currentDate, setCurrentDate] = useState(new Date());
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [holidays, setHolidays] = useState<Holiday[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Reminder form modal state
  const [showForm, setShowForm] = useState(false);
  const [editingReminder, setEditingReminder] = useState<Reminder | null>(null);
  const [selectedDate, setSelectedDate] = useState<string | undefined>();

  // Day reminders modal state
  const [showDayModal, setShowDayModal] = useState(false);
  const [selectedDayDate, setSelectedDayDate] = useState<string>('');

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [remindersRes, holidaysRes] = await Promise.all([
        getReminders(),
        getHolidays()
      ]);
      setReminders(remindersRes.data || []);
      setHolidays(holidaysRes.data || []);
    } catch (err) {
      setError('Failed to load data. Make sure the backend is running on http://localhost:8080');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  // Get reminders for selected day
  const selectedDayReminders = useMemo(() => {
    if (!selectedDayDate) return [];
    return reminders
      .filter(r => r.date === selectedDayDate)
      .sort((a, b) => a.time.localeCompare(b.time));
  }, [reminders, selectedDayDate]);

  const handlePrevMonth = () => {
    setCurrentDate(prev => new Date(prev.getFullYear(), prev.getMonth() - 1, 1));
  };

  const handleNextMonth = () => {
    setCurrentDate(prev => new Date(prev.getFullYear(), prev.getMonth() + 1, 1));
  };

  // Open form to add new reminder
  const handleAddReminder = (date: string) => {
    setEditingReminder(null);
    setSelectedDate(date);
    setShowForm(true);
  };

  // Open form to edit existing reminder
  const handleEditReminder = (reminder: Reminder) => {
    setShowDayModal(false); // Close day modal if open
    setEditingReminder(reminder);
    setSelectedDate(undefined);
    setShowForm(true);
  };

  // Close form
  const handleCloseForm = () => {
    setShowForm(false);
    setEditingReminder(null);
    setSelectedDate(undefined);
  };

  // Save reminder (create or update)
  const handleSaveReminder = async (data: ReminderRequest) => {
    try {
      if (editingReminder) {
        const response = await updateReminder(editingReminder.id, data);
        if (response.success && response.data) {
          setReminders(prev => 
            prev.map(r => r.id === editingReminder.id ? response.data : r)
          );
        }
      } else {
        const response = await createReminder(data);
        if (response.success && response.data) {
          setReminders(prev => [...prev, response.data]);
        }
      }
    } catch (err) {
      console.error('Failed to save reminder:', err);
      throw err;
    }
  };

  // Delete reminder
  const handleDeleteReminder = async (id: number) => {
    try {
      const response = await deleteReminder(id);
      if (response.success) {
        setReminders(prev => prev.filter(r => r.id !== id));
      }
    } catch (err) {
      console.error('Failed to delete reminder:', err);
      throw err;
    }
  };

  // Open day reminders modal
  const handleDayDoubleClick = (date: string) => {
    setSelectedDayDate(date);
    setShowDayModal(true);
  };

  // Close day reminders modal
  const handleCloseDayModal = () => {
    setShowDayModal(false);
    setSelectedDayDate('');
  };

  // Add reminder from day modal
  const handleAddFromDayModal = () => {
    setShowDayModal(false);
    handleAddReminder(selectedDayDate);
  };

  return (
    <div className="app">
      <header className="app-header">
        <Container>
          <h1>Calendar Notifications</h1>
          <p className="subtitle">Manage your reminders and view upcoming holidays</p>
        </Container>
      </header>

      <Container className="py-4">
        {error && (
          <Alert variant="danger" onClose={() => setError(null)} dismissible>
            {error}
          </Alert>
        )}

        <Row>
          <Col lg={8} className="mb-4">
            {loading ? (
              <Card className="text-center py-5">
                <Card.Body>
                  <Spinner animation="border" variant="primary" />
                  <p className="mt-2 text-muted">Loading calendar...</p>
                </Card.Body>
              </Card>
            ) : (
              <Calendar
                currentDate={currentDate}
                reminders={reminders}
                holidays={holidays}
                onPrevMonth={handlePrevMonth}
                onNextMonth={handleNextMonth}
                onAddReminder={handleAddReminder}
                onDayDoubleClick={handleDayDoubleClick}
              />
            )}
          </Col>

          <Col lg={4}>
            <Card className="shadow-sm">
              <Card.Body>
                <h5 className="card-title mb-3">
                  <span className="me-2">⚡</span>
                  Quick Actions
                </h5>
                <div className="d-grid gap-2">
                  <button 
                    className="btn btn-primary" 
                    onClick={() => handleAddReminder(new Date().toISOString().split('T')[0])}
                  >
                    ➕ Add Reminder
                  </button>
                  <button className="btn btn-outline-secondary" onClick={loadData} disabled={loading}>
                    {loading ? (
                      <>
                        <Spinner animation="border" size="sm" className="me-2" />
                        Refreshing...
                      </>
                    ) : (
                      '🔄 Refresh Data'
                    )}
                  </button>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>

      <footer className="app-footer">
        <Container>
          <small>Calendar Notifications App &copy; {new Date().getFullYear()}</small>
        </Container>
      </footer>

      {/* Reminder Form Modal */}
      <ReminderForm
        show={showForm}
        onClose={handleCloseForm}
        onSave={handleSaveReminder}
        onDelete={handleDeleteReminder}
        reminder={editingReminder}
        selectedDate={selectedDate}
      />

      {/* Day Reminders Modal */}
      <DayRemindersModal
        show={showDayModal}
        onClose={handleCloseDayModal}
        date={selectedDayDate}
        reminders={selectedDayReminders}
        onDelete={handleDeleteReminder}
        onEdit={handleEditReminder}
        onAdd={handleAddFromDayModal}
      />
    </div>
  );
}

export default App;
