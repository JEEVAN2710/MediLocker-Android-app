const express = require('express');
const app = express();
const nfcRoutes = require('./routes/nfcRoutes');

app.use(express.json());

// Register NFC routes
app.use('/api/nfc', nfcRoutes);

// Error handling for route not found
app.use((req, res) => {
    res.status(404).json({
        success: false,
        message: "Route not found"
    });
});

const PORT = process.env.PORT || 5000;
app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});

module.exports = app;
