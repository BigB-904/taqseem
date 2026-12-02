<?php
include "conn.php";
$email=mysqli_real_escape_string($conn, strtolower(trim($_POST['email'])));
$password=$_POST['password'];
$query="SELECT * FROM `users` WHERE `users`.`email` = '$email'";
$result=mysqli_query($conn,$query);
$response=array();
$response['status']=0;
$response['msg']="Wrong email or password";
if($result)
{
    $row=mysqli_fetch_array($result);
    if($row && password_verify($password,$row['password']))
    {
        $response['status']=1;
        $response['id']=$row['id'];
        $response['name']=$row['name'];
        $response['email']=$row['email'];
        $response['role']=$row['role'];
        $response['drive_code']="";
        $id=$row['id'];
        $drives=mysqli_query($conn,"SELECT `drives`.`code` FROM `members`, `drives` WHERE `members`.`drive_id` = `drives`.`id` AND `members`.`user_id` = $id ORDER BY `members`.`id` DESC");
        if($drives && mysqli_num_rows($drives)>0)
        {
            $last=mysqli_fetch_array($drives);
            $response['drive_code']=$last['code'];
        }
        $response['msg']="Successfully logged in";
    }
}
echo json_encode($response);

?>
