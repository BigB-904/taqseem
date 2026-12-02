<?php
include "conn.php";
include "drive_info.php";
$user_id=intval($_POST['user_id']);
$code=mysqli_real_escape_string($conn, strtoupper(trim($_POST['code'])));
$response=array();

$user=mysqli_query($conn,"SELECT * FROM `users` WHERE `id` = $user_id");
$result=mysqli_query($conn,"SELECT * FROM `drives` WHERE `drives`.`code` = '$code'");
if(!$user || mysqli_num_rows($user)==0 || !$result || mysqli_num_rows($result)==0)
{
    $response['status']=0;
    $response['msg']="No drive found";
    echo json_encode($response);
    exit();
}
$drive=mysqli_fetch_array($result);
$drive_id=$drive['id'];

$check=mysqli_query($conn,"SELECT * FROM `members` WHERE `drive_id` = $drive_id AND `user_id` = $user_id");
if(mysqli_num_rows($check)==0)
{
    $now=round(microtime(true)*1000);
    $joined=false;
    $tries=0;
    while(!$joined && $tries<5)
    {
        $last=mysqli_query($conn,"SELECT MAX(`token_end`) AS `last` FROM `members` WHERE `drive_id` = $drive_id");
        $row=mysqli_fetch_array($last);
        $start=intval($row['last'])+1;
        $end=$start+99;
        $query="INSERT INTO `members`(`drive_id`, `user_id`, `token_start`, `token_end`, `joined_at`) VALUES ('$drive_id','$user_id','$start','$end','$now')";
        if(mysqli_query($conn,$query))
        {
            $joined=true;
        }
        $tries=$tries+1;
    }
}

$response=drive_info($conn,$drive_id,$user_id);
$response['status']=1;
echo json_encode($response);

?>
