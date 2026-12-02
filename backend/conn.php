<?php
mysqli_report(MYSQLI_REPORT_OFF);
$conn= new mysqli("localhost", "root", "", "taqseem");
if($conn ->connect_error){
    die("failed");
}
$conn->set_charset("utf8mb4");
?>
