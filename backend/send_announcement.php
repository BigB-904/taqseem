<?php
include "conn.php";
include "fcm.php";

$drive_id=intval($_POST["drive_id"]);
$user_id=intval($_POST["user_id"]);
$text=mysqli_real_escape_string($conn, trim($_POST["text"]));
$to=$_POST["to"];

$res=array();

$check=mysqli_query($conn, "SELECT * FROM `drives` WHERE `id` = $drive_id AND `coordinator_id` = $user_id");
if(!$check || mysqli_num_rows($check)==0 || $text=="")
{
    $res["status"]=0;
    $res["msg"]="Failed to send";
    echo json_encode($res);
    exit();
}

$query="SELECT * FROM `members` WHERE `drive_id` = $drive_id AND `user_id` <> $user_id";
if($to=="pending")
{
    $query=$query." AND `pending` > 0";
}
$members=mysqli_query($conn, $query);
$now=round(microtime(true)*1000);
$sent=0;
$data=array();
$data['type']="announcement";
$data['text']=trim($_POST["text"]);
$data['by']=user_name($conn,$user_id);
while($member=mysqli_fetch_array($members))
{
    $to_id=$member['user_id'];
    if(mysqli_query($conn, "INSERT INTO `notifications`(`drive_id`, `user_id`, `from_id`, `type`, `text`, `created_at`) VALUES ('$drive_id','$to_id','$user_id','announcement','$text','$now')"))
    {
        $sent=$sent+1;
        send_push($conn,$to_id,$data);
    }
}
mysqli_query($conn, "INSERT INTO `notifications`(`drive_id`, `user_id`, `from_id`, `type`, `ref`, `text`, `created_at`) VALUES ('$drive_id','$user_id','$user_id','announcement','sent','$text','$now')");

    $res["status"]=1;
    $res["sent"]=$sent;
    $res["msg"]="Successfully sent";

    echo json_encode($res);

?>
