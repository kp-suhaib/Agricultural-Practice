import requests
def webscrp(place):
    res=requests.get("https://www.timeanddate.com/weather/india/"+place)



    dic={}
    rr=res.text.split('<div id=qlook class=bk-focus__qlook>')
    rr=rr[1].split('</div>')
    print(len(rr))

    ww=rr[2].split("Wind:")[1].split("k")[0]
    ws=ww.replace(" ","")
    print(ws)
    dic['ws']=ws
    Forecast=rr[2].split('Forecast:')[1].split("&")[0]
    Forecast=Forecast.split("/")


    maxtemp=Forecast[0].replace(" ","")
    mintemp=Forecast[1].replace(" ","")

    print(maxtemp,mintemp)
    dic['maxt']=maxtemp
    dic['mint']=mintemp
    #
    #
    rr=res.text.split("<div class=bk-focus__info>")
    rr=rr[1].split("</table>")[0]
    rr=rr.split("<tr>")

    pre=rr[5].split("</th><td>")[1].split(" ")[0]

    dic['pr']=pre
    hu=rr[6].split("</th><td>")[1].split("%")[0]
    dic['hu']=hu

    return dic

# print (webscrp("koduvally"))