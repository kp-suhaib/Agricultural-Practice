from flask import *

from src.dbconnectionnew import *


app = Flask(__name__)


@app.route('/login',methods=['post'])
def login():
    print(request.form)
    uname = request.form['uname']
    pswd = request.form['pswd']

    qry = "select * from login where `User Name`=%s and Password=%s and Type='user'"
    res = selectone(qry, (uname,pswd))

    if res is None:
        return jsonify({"task": "failed"})
    else:
        return jsonify({"task": "valid", "id": res['L_id']})


@app.route('/user_register', methods=['post'])
def user_register():
    try:
        fname = request.form['fname']
        lname = request.form['lname']
        place = request.form['place']
        post = request.form['post']
        pin = request.form['pin']
        email = request.form['email']
        phone = request.form['phone']
        uname = request.form['uname']
        pswd  = request.form['pswd']

        qry = "insert into login values(null,%s,%s,'user')"
        id = iud(qry,(uname,pswd))

        qry = "insert into users values(null,%s,%s,%s,%s,%s,%s,%s,%s)"

        iud(qry, (id, fname, lname, place, pin, post, phone, email))

        return jsonify({"task": "valid"})
    except:
        return jsonify({"task": "invalid"})


@app.route('/view_reply', methods=['post'])
def view_reply():
    id = request.form['id']
    qry = "select * from complaints where l_id=%s"
    res = selectall2(qry,id)
    print(res)
    return jsonify(res)


@app.route('/send_complaint', methods=['post'])
def send_complaint():
    complaint = request.form['complaint']
    id = request.form['id']

    qry = "insert into complaints values(null,%s,%s,CURDATE(),'pending')"
    iud(qry, (id,complaint))

    return jsonify({"task": "valid"})


@app.route('/send_feedback', methods=['post'])
def send_feedback():
    feedback = request.form['feedback']
    id = request.form['id']
    fid = request.form['fid']

    qry = "insert into feedback values(null,%s,%s,%s,CURDATE())"
    iud(qry, (fid,id,feedback,))

    return jsonify({"task": "valid"})


@app.route('/send_rating', methods=['post'])
def send_rating():
    print("rating===== ",request.form)
    rating = request.form['rating']
    id = request.form['id']
    fid = request.form['fid']

    qry = "INSERT INTO `rating` VALUES(NULL,%s,%s,%s,CURDATE())"
    iud(qry, (id,fid,rating,))

    return jsonify({"task": "valid"})


@app.route('/send_request', methods=['post'])
def send_request():
    print("rating===== ",request.form)
    iid = request.form['iid']
    qty = request.form['qty']
    lid = request.form['id']

    qry = "INSERT INTO `request` VALUES(NULL,%s,%s,CURDATE(),%s,'pending')"
    iud(qry, (lid,iid,qty))

    return jsonify({"task": "valid"})


@app.route('/view_farmer', methods=['post'])
def view_farmer():
    qry = "SELECT `farmer`.`firstname`,`lastname`,`farmer`.`l_id` FROM `farmer` JOIN `login` ON `farmer`.`l_id`=`login`.`L_id` WHERE `login`.`Type`='farmer'"
    res = selectall(qry)
    print(res)
    return jsonify(res)


@app.route('/view_feedback', methods=['post'])
def view_feedback():
    print(request.form)
    id = request.form['lid']
    qry = "SELECT `farmer`.`firstname`,`lastname`,`feedback`.* FROM `feedback` JOIN `farmer` ON `feedback`.`farmer_id`=`farmer`.`l_id` WHERE `feedback`.`l_id`=%s"
    res = selectall2(qry,id)
    print(res,"===")
    return jsonify(res)


@app.route('/search_item', methods=['post'])
def search_item():
    print(request.form)
    item = request.form['search']
    qry = "SELECT * FROM `item` JOIN `farmer` ON `item`.`f_id`=`farmer`.`l_id` WHERE `item` LIKE '%"+item+"%' "
    res = selectall(qry)
    print(res,"===")
    return jsonify(res)


@app.route('/view_status', methods=['post'])
def view_status():
    print(request.form)
    id = request.form['lid']
    qry = "SELECT * FROM `request` JOIN `item` ON `request`.`request`=`item`.`i_id` WHERE `request`.`l_id`=%s"
    res = selectall2(qry,id)
    print(res,"===")
    return jsonify(res)


@app.route('/view_rating', methods=['post'])
def view_rating():
    print(request.form)
    id = request.form['lid']
    qry = "SELECT `farmer`.`firstname`,`lastname`,`rating`.* FROM `rating` JOIN `farmer` ON `rating`.`farmer_id`=`farmer`.`l_id` where rating.u_id=%s"
    res = selectall2(qry,id)
    print(res,"===")
    return jsonify(res)


@app.route('/pay', methods=['post'])
def pay():
    print(request.form,"===")
    bank = request.form['bank']
    acc = request.form['acc']
    pin = request.form['pin']
    ifsc = request.form['ifsc']
    id = request.form['id']
    amnt = request.form['amount']
    rid = request.form['rid']

    qry = "SELECT * FROM `bank` WHERE `bank`=%s AND `ifsc`=%s AND `acc_no`=%s AND `pin`=%s AND `lid`=%s"
    res = selectone(qry,(bank,ifsc,acc,pin,id))
    print(res)
    if res is None:
        return jsonify({"task":"invalid"})
    elif(int(amnt)>res['balance']):
        print("insuff")
        return jsonify({"task": "insuff"})
    else:
        qry = "INSERT INTO `payment` VALUES(NULL,%s,%s,CURDATE())"
        iud(qry,(rid,amnt))
        qry ="UPDATE `request` SET STATUS='payed' WHERE r_id=%s"
        iud(qry,(rid))
        qry = "update bank set balance=balance-%s where id=%s"
        iud(qry,(amnt,res['id']))
        return jsonify({"task": "success"})


app.run(host='0.0.0.0', port=5000)
