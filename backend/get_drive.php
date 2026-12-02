<?php
include "conn.php";
include "drive_info.php";
$code=mysqli_real_escape_string($conn, strtoupper(trim($_POST['code'])));
$query="SELECT * FROM `drives` WHERE `drives`.`code` = '$code'";
$result=mysqli_query($conn,$query);
$response=array();
if($result && mysqli_num_rows($result)>0)
{
    $row=mysqli_fetch_array($result);
    $response=drive_info($conn,$row['id'],0);
    $response['status']=1;
}
else
{
    $response['status']=0;
    $response['msg']="No drive found";
}
echo json_encode($response);

?>
