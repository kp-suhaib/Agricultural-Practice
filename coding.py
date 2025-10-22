from flask import *
from src.dbconnectionnew import *
import functools
import os
from src.NB import predictfn
from src.web_scrap import *

from werkzeug.utils import *

app=Flask(__name__)

app.secret_key = "7412589632"


def login_required(func):
    @functools.wraps(func)
    def secure_function():
        if "lid" not in session:
            return render_template('login_index.html')
        return func()

    return secure_function


@app.route('/logout')
def logout():
    session.clear()
    return redirect('/')



@app.route('/')
def login():
    return render_template("login_index.html")


@app.route('/login_code',methods =['post'])
def login_code():
    uname = request.form['textfield']
    pswd = request.form['textfield2']
    qry = "select * from login where `User Name` = %s and Password = %s"
    val = (uname,pswd)
    res = selectone(qry,val)
    if res is None :
        return '''<script>alert("invalid username or password");window.location = "/"</script>'''
    if res['Type'] == "admin":
        session['lid'] = res['L_id']
        return '''<script>alert("welcome");window.location = "admin_home"</script>'''

    if res['Type'] == "farmer":
        session['lid'] = res['L_id']
        return '''<script>alert("welcome");window.location = "farmer_home"</script>'''
    else:
        return '''<script>alert("invalid username or password");window.location = "/"</script>'''


@app.route('/farmer_register', methods=['post'])
def farmer_register():
    try:
        fname = request.form['textfield']
        lname = request.form['textfield2']
        place = request.form['textfield3']
        pin = request.form['textfield4']
        post = request.form['textfield5']
        phone = request.form['textfield6']
        email = request.form['textfield7']
        username = request.form['textfield8']
        password = request.form['textfield9']

        qry = "INSERT INTO `login` VALUES(NULL,%s,%s,'pending')"
        id = iud(qry, (username,password))

        qry = "INSERT INTO `farmer` VALUES(NULL,%s,%s,%s,%s,%s,%s,%s,%s)"
        iud(qry,(id,fname,lname,place,pin,post,phone,email))

        return '''<script>alert("Registered successfully");window.location="/"</script>'''
    except:
        return '''<script>alert("Username already in use");window.location="farmer_registration"</script>'''


@app.route('/user_registration')
@login_required
def user_registration():
    return render_template("usersregistration1.html")


@app.route('/view_user')
@login_required
def view_user():
    qry = "select * from users"
    res = selectall(qry)
    return render_template("view user.html", val=res)


@app.route('/add_and_manage_notificatin')
@login_required
def add_and_manage_notificatin():
    qry = "SELECT * FROM `notification`"
    res = selectall(qry)
    return render_template("addandmanagenotification.html",val = res)


@app.route('/delete_notification')
@login_required
def delete_notification():
    id = request.args.get('id')
    qry = "delete from notification where n_id = %s"
    iud(qry,id)

    return '''<script>alert("Deleted");window.location="add_and_manage_notificatin"</script>'''


@app.route('/add_notification', methods=['post'])
@login_required
def add_notification():
    notification = request.form['textfield']
    qry = "INSERT INTO `notification` VALUES(NULL,%s,CURDATE())"
    iud(qry,notification)

    return '''<script>alert("Added");window.location="add_and_manage_notificatin"</script>'''


@app.route('/add_and_manage_notificatin2', methods=['post'])
@login_required
def add_and_manage_notificatin2():
    return render_template("Addandmanagenotification2.html")


@app.route('/add_and_manage_govt_policies')
@login_required
def add_and_manage_govt_policies():
    qry = "SELECT * FROM `policies`"
    res = selectall(qry)
    return render_template("AddandmaNgegovtpolicies.html", val = res )


@app.route('/delete_policy')
@login_required
def delete_policy():
    id = request.args.get('id')
    qry = "Delete from policies where p_id=%s"
    iud(qry,id)
    return '''<script>alert("Deleted");window.location="add_and_manage_govt_policies"</script>'''


@app.route('/add_policy', methods=['post'])
@login_required
def add_policy():
    policy =  request.form['textfield']
    details =  request.form['textfield2']
    qry = "insert into policies values(null,%s,%s,curdate())"
    iud(qry,(policy,details))
    return '''<script>alert("Added");window.location="add_and_manage_govt_policies"</script>'''


@app.route('/add_and_manage_govt_policies2', methods=['post'])
@login_required
def add_and_manage_govt_policies2():
    return render_template("addandmanagegovtpolicies2.html")


@app.route('/edit_govt_policy')
@login_required
def edit_govt_policy():
    id = request.args.get('id')
    session['pid'] = id

    qry = "select * from policies where p_id=%s"
    res = selectone(qry,id)

    return render_template("edit_govt_policy.html", val=res)


@app.route('/update_policy',methods=['post'])
@login_required
def update_policy():
    policy = request.form['textfield']
    details = request.form['textfield2']

    qry = "update policies set Policies=%s , Details=%s where p_id=%s"

    iud(qry,(policy,details,session['pid']))

    return '''<script>alert("Updated");window.location="add_and_manage_govt_policies"</script>'''

@app.route('/crop')
@login_required
def crop():
    qry = "select * from crop"
    res = selectall(qry)
    return render_template("Crop.html", val=res)


@app.route('/delete_crop')
@login_required
def delete_crop():
    id = request.args.get('id')
    qry = "Delete from crop where cropid=%s"
    iud(qry,id)
    return '''<script>alert("Deleted");window.location="crop"</script>'''


@app.route('/add_crop', methods=['post'])
@login_required
def add_crop():
    return render_template("add_crop.html")


@app.route('/insert_crop', methods=['post'])
@login_required
def insert_crop():
    crop = request.form['textfield']
    item = request.form['textfield2']
    qry = "INSERT INTO `crop` VALUES(NULL,%s,%s)"
    iud(qry,(crop,item))
    return '''<script>alert("Added");window.location="crop"</script>'''


@app.route('/add_fertilizer', methods=['post'])
@login_required
def add_fertilizer():
    return render_template("add_fertilizer.html")


@app.route('/insert_fertilizer', methods=['post'])
@login_required
def insert_fertilizer():
    fert = request.form['textfield']
    item = request.form['textfield2']
    qry = "INSERT INTO `fertilizers` VALUES(NULL,%s,%s)"
    iud(qry,(fert,item))
    return '''<script>alert("Added");window.location="Fertilizer"</script>'''


@app.route('/delete_fertilizer')
@login_required
def delete_fertilizer():
    id = request.args.get('id')
    qry = "delete from fertilizers where ferid=%s"
    iud(qry,id)
    return '''<script>alert("Deleted");window.location="Fertilizer"</script>'''


@app.route('/Fertilizer')
@login_required
def fertilizer():

    qry = "select * from fertilizers"
    res = selectall(qry)

    return render_template("Fertilizer.html", val=res)


@app.route('/compaints_or_view_reply')
@login_required
def compaints_or_view_reply():
    return render_template("complaints and view reply.html")


@app.route('/reply')
@login_required
def reply():
    id = request.args.get('id')
    session['cid'] = id
    return render_template("reply.html")


@app.route('/insert_reply', methods=['post'])
@login_required
def insert_reply():
    complaint = request.form['textfield']
    qry = "UPDATE `complaints` SET `replay`=%s WHERE `comid`=%s"
    iud(qry,(complaint,session['cid']))

    return '''<script>alert("Success");window.location="compaints_or_view_reply"</script>'''

@app.route('/search_complaint', methods=['post'])
@login_required
def serach_complaint():
    type = request.form['select']

    if type == "User":
        qry = "SELECT `users`.`firstname`,`lastname`,`complaints`.* FROM `complaints` JOIN `users` ON `complaints`.`l_id`=`users`.`l_id` where replay='pending'"
        res = selectall(qry)
        return render_template("complaints and view reply.html", val=res, type=type)
    else:
        qry = "SELECT `farmer`.`firstname`,`lastname`,`complaints`.* FROM `complaints` JOIN `farmer` ON `complaints`.`l_id`=`farmer`.`l_id` where replay='pending'"
        res = selectall(qry)
        return render_template("complaints and view reply.html", val=res, type=type)


@app.route('/feedback')
@login_required
def feedback():
    qry = "select user.firstname,lastname,feedback.* from feedback join user on feedback.l_id=user.l_id"
    res = selectall(qry)
    return render_template("feedback1.html", val=res )


@app.route('/search_items')
@login_required
def search_items():
    return render_template("Search items.html")


@app.route('/search_items2')
@login_required
def search_items2():
    return render_template("Searchitems2.html")


@app.route('/requestforitem_or_view_status_and_payment')
@login_required
def requestforitem_or_view_status_and_payment():
    return render_template("Rqst foritemorVeiwsts&pym.html")


@app.route('/block_user')
@login_required
def block_user():
    qry = "SELECT `users`.*, `login`.`Type` FROM `users` JOIN `login` ON `users`.`l_id`=`login`.`L_id`"
    res = selectall(qry)
    return render_template("block User.html", val=res)


@app.route('/block_user2')
@login_required
def block_user2():
    id = request.args.get('id')
    qry = "UPDATE `login` SET `Type`='blocked' WHERE `L_id`=%s"
    iud(qry,id)

    return '''<script>alert("Blocked");window.location="block_user"</script>'''


@app.route('/unblock_user')
@login_required
def unblock_user():
    id = request.args.get('id')
    qry = "UPDATE `login` SET `Type`='user' WHERE `L_id`=%s"
    iud(qry,id)

    return '''<script>alert("Unblocked");window.location="block_user"</script>'''


@app.route('/block_farmer2')
@login_required
def block_farmer2():
    id = request.args.get('id')
    qry = "UPDATE `login` SET `Type`='blocked' WHERE `L_id`=%s"
    iud(qry,id)

    return '''<script>alert("Blocked");window.location="block_farmer"</script>'''


@app.route('/unblock_farmer')
@login_required
def unblock_farmer():
    id = request.args.get('id')
    qry = "UPDATE `login` SET `Type`='farmer' WHERE `L_id`=%s"
    iud(qry,id)

    return '''<script>alert("Unblocked");window.location="block_farmer"</script>'''


@app.route('/block_farmer')
@login_required
def block_farmer():
    qry = "SELECT `farmer`.*, `login`.`Type` FROM `farmer` JOIN `login` ON `farmer`.`l_id`=`login`.`L_id`"
    res = selectall(qry)
    return render_template("block Farmer.html", val=res)


#===============================================================farmer====================================================


@app.route('/framer_verification')
@login_required
def framer_verification():
    q="SELECT `farmer`.*,login.type FROM `farmer` JOIN `login` ON `login`.`L_id`=`farmer`.`l_id` "
    res=selectall(q)
    return render_template("farmer verification.html",val=res)


@app.route('/accept_farmer')
@login_required
def accept_farmer():
    id = request.args.get('id')
    qry = "update login set type='farmer' where L_id=%s"
    iud(qry,id)
    return '''<script>alert("Accepted");window.location="framer_verification"</script>'''


@app.route('/reject_farmer')
@login_required
def reject_farmer():
    id = request.args.get('id')
    qry = "update login set type='rejected' where L_id=%s"
    iud(qry,id)
    return '''<script>alert("Rejected");window.location="framer_verification"</script>'''


@app.route('/view_farmer')
@login_required
def view_farmer():
    return render_template("view farmer.html")


@app.route('/farmer_registration')
def farmer_registration():
    return render_template("farmer reg.html")


@app.route('/view_govt_policies')
@login_required
def view_govt_policies():
    qry = "SELECT * FROM `policies`"
    res = selectall(qry)
    return render_template("Viewgovtpolicie2.html", val=res)


@app.route('/notification')
@login_required
def notification():
    qry = "select * from notification"
    res = selectall(qry)
    return render_template("Notification.html", val=res)


@app.route('/fa_crop')
@login_required
def fa_crop():
    qry = "select * from crop"
    res = selectall(qry)
    return render_template("Fcrop.html", val=res)


@app.route('/fa_fertilizer')
@login_required
def fa_fertilizer():
    qry = "select * from fertilizers"
    res = selectall(qry)
    return render_template("Ffertilizer.html", val=res)


@app.route('/add_and_manage_item')
@login_required
def add_and_manage_item():
    qry = "SELECT * FROM `item` WHERE `f_id`=%s"
    res = selectall2(qry, session['lid'])
    return render_template("Addandmangeitem.html", val=res)


@app.route('/add_item', methods=['post'])
@login_required
def add_item():
    return render_template("add_item.html")


@app.route('/insert_item', methods=['post'])
@login_required
def insert_item():
    item = request.form['textfield']
    details = request.form['textfield2']
    price = request.form['textfield3']
    file = request.files['file']

    fname = secure_filename(file.filename)
    file.save(os.path.join('static/uploads',fname))

    qry = "INSERT INTO `item` VALUES(NULL,%s,%s,%s,%s,%s)"
    iud(qry,(session['lid'],item,price,details,fname))
    return '''<script>alert("Added");window.location="add_and_manage_item"</script>'''


@app.route('/insert_complaint', methods=['post'])
@login_required
def insert_complaint():
    complaint = request.form['textfield']
    qry = "INSERT INTO `complaints` VALUES(NULL,%s,%s,CURDATE(),'pending')"
    iud(qry,(session['lid'],complaint))
    return '''<script>alert("Added");window.location="complaints_and_view_reply"</script>'''


@app.route('/delete_item')
@login_required
def delete_item():
    id = request.args.get('id')
    qry = "delete from item where i_id = %s"
    iud(qry,id)

    return '''<script>alert("Deleted");window.location="add_and_manage_item"</script>'''


@app.route('/add_and_manage_item2')
@login_required
def add_and_manage_item2():
    return render_template("Addandmanageitem2.html")


@app.route('/view_req_and_update_status')
@login_required
def view_req_and_update_status():

    qry = "SELECT `users`.`firstname`,`lastname`,`item`.`item`,`request`.qty,`request`,`date`,`status`,r_id FROM `request` JOIN `users` ON `request`.`l_id`=`users`.`l_id` JOIN `item` ON `request`.`request`=`item`.`i_id` WHERE `item`.`f_id`=%s"
    res = selectall2(qry,session['lid'])
    return render_template("view req and update status.html", val=res)


@app.route('/pay_details')
@login_required
def pay_details():
    id = request.args.get('id')
    qry = "SELECT * FROM `payment` WHERE `rid`=%s"
    res = selectall2(qry,id)
    print(res)
    return render_template("pay_details.html", val=res)


@app.route('/accept_req')
def accept_req():
    id = request.args.get('id')
    qry = "UPDATE`request` SET `status`='accept' WHERE `r_id` = %s"
    iud(qry,id)
    return '''<script>alert("Accepted");window.location="view_req_and_update_status"</script>'''


@app.route('/reject_req')
def reject_req():
    id = request.args.get('id')
    qry = "UPDATE`request` SET `status`='reject' WHERE `r_id` = %s"
    iud(qry,id)
    return '''<script>alert("rejected");window.location="view_req_and_update_status"</script>'''


@app.route('/update_status')
@login_required
def update_status():
    return render_template("Update status.html")


@app.route('/f_feedback')
@login_required
def f_feedback():
    qry = "SELECT `users`.`firstname`,`firstname`,`feedback`.* FROM `feedback` JOIN `users` ON `feedback`.l_id=`users`.l_id where feedback.farmer_id=%s"
    res = selectall2(qry,session['lid'])
    return render_template("FFeedback.html", val=res)


@app.route('/view_rating')
@login_required
def view_rating():
    qry = "SELECT `users`.`firstname`,`firstname`,`rating`.* FROM `rating` JOIN `users` ON `rating`.u_id=`users`.l_id where rating.farmer_id=%s"
    res = selectall2(qry,session['lid'])
    return render_template("Rating.html", val=res)


@app.route('/complaints_and_view_reply')
@login_required
def complaints_and_view_reply():
    qry = "SELECT * FROM `complaints` WHERE `l_id`=%s"
    res = selectall2(qry,session['lid'])
    return render_template("Complaint and view reply.html", val=res)


@app.route('/admin_home')
@login_required
def admin_home():
    return render_template("admin home.html")


@app.route('/send_complaint', methods=['post'])
@login_required
def send_complaint():
    return render_template("send_complaint.html")


@app.route('/farmer_home')
@login_required
def farmer_home():
    return render_template("farmer home.html")



















@app.route('/pediction',methods=['post','get'])
@login_required
def pediction():
    return render_template("croppredict.html")



@app.route('/pediction1',methods=['post','get'])
@login_required
def pediction1():
    n=float(request.form['textfield'])
    p=float(request.form['textfield2'])
    k=float(request.form['textfield3'])
    ph=float(request.form['textfield6'])
    rainfall=float(request.form['rainfall'])
    place=request.form['textfield7']
    res1=webscrp(place)
    print(res1,"scrap")
    hu=res1['hu']
    mint=res1['mint']
    maxt=res1['maxt']
    temp=int(mint)+int(maxt)/2
    row=[n,p,k,hu,temp,ph,rainfall]
    res=predictfn(row)

    return render_template("result.html",res=res)




app.run(debug=True)@app.route('/crop')

