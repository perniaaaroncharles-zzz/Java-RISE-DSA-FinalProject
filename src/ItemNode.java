// This holds all the details about one lost or found item.
final class ItemNode {
    final String id;
    String reportType;
    String reporterName;
    String studentId;
    String college;
    String program;
    String contact;
    String itemName;
    String description;
    String category;
    String date;
    String location;
    String status;
    String imagePath;
    String deletedDate = "";
    String returnedDate = "";
    String undoLocation = "MAIN";
    ItemNode next;
    // Creates a complete item record from the report form.
    ItemNode(String id, String reportType, String reporterName, String studentId,
            String college, String contact, String itemName, String description, String category,
            String date, String location, String status, String imagePath) {
        this.id = id;
        this.reportType = reportType;
        this.reporterName = reporterName;
        this.studentId = studentId;
        this.college = college;
        this.program = "";
        this.contact = contact;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.status = status;
        this.imagePath = imagePath == null ? "" : imagePath;
    }
    // Creates a copy of another item record.
    ItemNode(ItemNode item) {
        this(item.id, item.reportType, item.reporterName, item.studentId, item.college,
            item.contact, item.itemName, item.description, item.category, item.date,
            item.location, item.status, item.imagePath);
        this.program = item.program;
        this.deletedDate = item.deletedDate;
        this.returnedDate = item.returnedDate;
        this.undoLocation = item.undoLocation;
    }
}
