-- Default Income Categories
INSERT INTO categories (name, description, type, color, icon, created_at, updated_at) VALUES
('Salary', 'Monthly salary from employment', 'INCOME', '#28a745', '💰', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Freelance', 'Income from freelance work', 'INCOME', '#17a2b8', '💼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Investment', 'Returns from investments', 'INCOME', '#6f42c1', '📈', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Business', 'Income from business activities', 'INCOME', '#fd7e14', '🏢', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Rental', 'Income from rental properties', 'INCOME', '#20c997', '🏠', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Gift', 'Money received as gifts', 'INCOME', '#e83e8c', '🎁', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Other Income', 'Other sources of income', 'INCOME', '#6c757d', '💵', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Default Expense Categories
INSERT INTO categories (name, description, type, color, icon, created_at, updated_at) VALUES
('Food & Dining', 'Restaurants, groceries, and food delivery', 'EXPENSE', '#dc3545', '🍕', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Transportation', 'Gas, public transport, car maintenance', 'EXPENSE', '#007bff', '🚗', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Shopping', 'Clothing, electronics, and general shopping', 'EXPENSE', '#6f42c1', '🛍️', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Entertainment', 'Movies, games, streaming services', 'EXPENSE', '#fd7e14', '🎬', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Bills & Utilities', 'Electricity, water, internet, phone', 'EXPENSE', '#28a745', '📄', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Healthcare', 'Medical expenses, insurance, pharmacy', 'EXPENSE', '#dc3545', '🏥', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Education', 'Books, courses, tuition fees', 'EXPENSE', '#17a2b8', '📚', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Travel', 'Vacation, business trips, accommodation', 'EXPENSE', '#20c997', '✈️', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Home & Garden', 'Rent, mortgage, home improvement', 'EXPENSE', '#6c757d', '🏠', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Personal Care', 'Salon, spa, personal hygiene', 'EXPENSE', '#e83e8c', '💄', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Fitness', 'Gym membership, sports equipment', 'EXPENSE', '#fd7e14', '💪', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Insurance', 'Health, car, life insurance premiums', 'EXPENSE', '#6c757d', '🛡️', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Taxes', 'Income tax, property tax, other taxes', 'EXPENSE', '#dc3545', '📋', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Other Expenses', 'Miscellaneous expenses', 'EXPENSE', '#6c757d', '💸', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
