<?php
include "conn.php";
$user_id=intval($_POST['user_id']);
$token=mysqli_real_escape_string($conn, $_POST['token']);
mysqli_query($conn,"UPDATE `users` SET `fcm_token` = '' WHERE `fcm_token` = '$token' AND `id` <> $user_id");
$query="UPDATE `users` SET `fcm_token` = '$token' WHERE `users`.`id` = $user_id";
$result=mysqli_query($conn,$query);
$response=array();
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
