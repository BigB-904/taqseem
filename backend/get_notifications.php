<?php

include "conn.php";
$drive_id=intval($_POST['drive_id']);
$user_id=intval($_POST['user_id']);
$query="SELECT `notifications`.*, `users`.`name` AS `from_name` FROM `notifications` LEFT JOIN `users` ON `notifications`.`from_id` = `users`.`id` WHERE `notifications`.`drive_id` = $drive_id AND `notifications`.`user_id` = $user_id ORDER BY `notifications`.`id` DESC LIMIT 100";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['notifications']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=array();
        $data['id']=$row['id'];
        $data['type']=$row['type'];
        $data['ref']=$row['ref'];
        $data['text']=$row['text'];
        $data['from_name']="";
        if($row['from_name']!=null)
        {
            $data['from_name']=$row['from_name'];
        }
        $data['created_at']=$row['created_at'];
        array_push($response['notifications'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
