<?php
include "conn.php";
$id=intval($_POST['id']);
$user_id=intval($_POST['user_id']);
$action=$_POST['action'];
$response=array();

$query="SELECT `duplicates`.* FROM `duplicates`, `drives` WHERE `duplicates`.`drive_id` = `drives`.`id` AND `duplicates`.`id` = $id AND `drives`.`coordinator_id` = $user_id";
$result=mysqli_query($conn,$query);
if(!$result || mysqli_num_rows($result)==0)
{
    $response['status']=0;
    $response['msg']="Failed to update";
    echo json_encode($response);
    exit();
}
$row=mysqli_fetch_array($result);
$a=$row['family_a'];
$b=$row['family_b'];

if($action=="merge")
{
    mysqli_query($conn,"UPDATE `handovers` SET `family_uid` = '$a' WHERE `handovers`.`family_uid` = '$b'");
    mysqli_query($conn,"UPDATE `families` SET `merged_into` = '$a' WHERE `families`.`uid` = '$b'");
    mysqli_query($conn,"UPDATE `duplicates` SET `status` = 'merged' WHERE `status` = 'pending' AND (`family_a` = '$b' OR `family_b` = '$b')");
    $result=mysqli_query($conn,"UPDATE `duplicates` SET `status` = 'merged' WHERE `duplicates`.`id` = $id");
}
else
{
    $result=mysqli_query($conn,"UPDATE `duplicates` SET `status` = 'different' WHERE `duplicates`.`id` = $id");
}

if($result)
{
    $response['status']=1;
    $response['msg']="Successfully updated";
}
else
{
    $response['status']=0;
    $response['msg']="Failed to update";
}
echo json_encode($response);

?>
