<?php
include "conn.php";
$drive_id=intval($_POST['drive_id']);
$user_id=intval($_POST['user_id']);
$last=mysqli_query($conn,"SELECT MAX(`token_end`) AS `last` FROM `members` WHERE `drive_id` = $drive_id");
$row=mysqli_fetch_array($last);
$start=intval($row['last'])+1;
$end=$start+99;
$query="UPDATE `members` SET `token_start` = '$start', `token_end` = '$end' WHERE `members`.`drive_id` = $drive_id AND `members`.`user_id` = $user_id";
$result=mysqli_query($conn,$query);
$response=array();
if($result && mysqli_affected_rows($conn)>0)
{
    $response['status']=1;
    $response['token_start']=$start;
    $response['token_end']=$end;
    $response['msg']="Successfully updated";
}
else
{
    $response['status']=0;
    $response['msg']="Failed to update";
}
echo json_encode($response);

?>
