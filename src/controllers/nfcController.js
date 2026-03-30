exports.getWriteKey = (req, res) => {
    try {
        // In a real app, these would be fetched from a secure database or environment
        const writeKey = process.env.NFC_WRITE_KEY || "FFFFFFFFFFFF";
        const masterKey = process.env.NFC_MASTER_KEY || "000000000000";
        
        res.status(200).json({
            success: true,
            writeKey: writeKey,
            masterKey: masterKey,
            message: "NFC keys retrieved successfully"
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            message: "Failed to retrieve NFC keys",
            error: error.message
        });
    }
};
