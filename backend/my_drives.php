<?php
include "conn.php";
include "drive_info.php";
$user_id=intval($_POST['user_id']);
$query="SELECT * FROM `drives` WHERE `drives`.`coordinator_id` = $user_id ORDER BY `drives`.`starts` DESC";
$result=mysqli_query($conn,$query);
$response=array();
if($result)
{
    $response['drives']=array();
    while($row=mysqli_fetch_array($result))
    {
        $data=drive_info($conn,$row['id'],$user_id);
        array_push($response['drives'],$data);
    }
}
else
{
    $response['msg']="No data found";
}
echo json_encode($response);

?>
