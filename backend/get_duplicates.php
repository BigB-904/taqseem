<?php

include "conn.php";
$drive_id=intval($_POST['drive_id']);
$query="SELECT * FROM `duplicates` WHERE `duplicates`.`drive_id` = $drive_id AND `duplicates`.`status` = 'pending' ORDER BY `duplicates`.`id` ASC";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['duplicates']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=array();
        $data['id']=$row['id'];
        $data['family_a']=$row['family_a'];
        $data['family_b']=$row['family_b'];
        $data['status']=$row['status'];
        $data['created_at']=$row['created_at'];
        array_push($response['duplicates'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
