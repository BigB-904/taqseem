<?php

include "conn.php";
$drive_id=intval($_POST['drive_id']);
$user_id=intval($_POST['user_id']);
$pending=intval($_POST['pending']);
$now=round(microtime(true)*1000);
mysqli_query($conn,"UPDATE `members` SET `pending` = '$pending', `last_sync` = '$now' WHERE `members`.`drive_id` = $drive_id AND `members`.`user_id` = $user_id");
$query="SELECT `families`.*, `users`.`name` AS `added_by_name` FROM `families`, `users` WHERE `families`.`added_by` = `users`.`id` AND `families`.`drive_id` = $drive_id AND `families`.`merged_into` = '' ORDER BY `families`.`id` ASC";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['families']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=array();
        $data['uid']=$row['uid'];
        $data['token']=$row['token'];
        $data['name']=$row['name'];
        $data['cnic']=$row['cnic'];
        $data['phone']=$row['phone'];
        $data['area']=$row['area'];
        $data['members']=$row['members'];
        $data['needs']=$row['needs'];
        $data['urgency']=$row['urgency'];
        $data['added_by']=$row['added_by'];
        $data['added_by_name']=$row['added_by_name'];
        $data['created_at']=$row['created_at'];
        if($row['photo']!="")
        {
            $data['photo']="http://".$_SERVER['HTTP_HOST']."/taqseem/".$row['photo'];
        }
        else
        {
            $data['photo']="";
        }
        array_push($response['families'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
