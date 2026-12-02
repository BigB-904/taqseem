<?php

include "conn.php";
$drive_id=intval($_POST['drive_id']);
$query="SELECT `members`.*, `users`.`name`, `drives`.`coordinator_id` FROM `members`, `users`, `drives` WHERE `members`.`user_id` = `users`.`id` AND `members`.`drive_id` = `drives`.`id` AND `members`.`drive_id` = $drive_id ORDER BY `members`.`id` ASC";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['members']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=array();
        $data['user_id']=$row['user_id'];
        $data['name']=$row['name'];
        $data['coordinator']=0;
        if($row['user_id']==$row['coordinator_id'])
        {
            $data['coordinator']=1;
        }
        $data['pending']=$row['pending'];
        $data['last_sync']=$row['last_sync'];
        array_push($response['members'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
