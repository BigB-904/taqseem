<?php

include "conn.php";
$drive_id=intval($_POST['drive_id']);
$query="SELECT `handovers`.*, `users`.`name` AS `given_by_name` FROM `handovers`, `users` WHERE `handovers`.`given_by` = `users`.`id` AND `handovers`.`drive_id` = $drive_id ORDER BY `handovers`.`id` ASC";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['handovers']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=array();
        $data['uid']=$row['uid'];
        $data['family_uid']=$row['family_uid'];
        $data['given_by']=$row['given_by'];
        $data['given_by_name']=$row['given_by_name'];
        $data['created_at']=$row['created_at'];
        if($row['photo']!="")
        {
            $data['photo']="http://".$_SERVER['HTTP_HOST']."/taqseem/".$row['photo'];
        }
        else
        {
            $data['photo']="";
        }
        $data['items']=array();
        $uid=$row['uid'];
        $items=mysqli_query($conn,"SELECT * FROM `handover_items` WHERE `handover_uid` = '$uid' ORDER BY `id` ASC");
        while($item=mysqli_fetch_array($items))
        {
            $one=array();
            $one['item_id']=$item['item_id'];
            $one['qty']=$item['qty'];
            $one['reason']=$item['reason'];
            array_push($data['items'],$one);
        }
        array_push($response['handovers'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
