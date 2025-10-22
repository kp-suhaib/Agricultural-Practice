
import numpy as np

X = []
y = []
Xstring = []
ystring = []

disx = []
disy = []
disclass=['rice', 'maize', 'chickpea', 'kidneybeans', 'pigeonpeas', 'mothbeans', 'mungbean', 'blackgram', 'lentil', 'pomegranate', 'banana', 'mango', 'grapes', 'watermelon', 'muskmelon', 'apple', 'orange', 'papaya', 'coconut', 'cotton', 'jute', 'coffee']


def traing():

    training_data = np.loadtxt("dataset.txt", dtype=str, delimiter=",")
    for record in training_data:
        print(record)

        if record[0] != '':

            lis = []


            ystring.append(disclass.index(record[7]))
            ystring.append(disclass.index(record[7]))
            ystring.append(disclass.index(record[7]))

            for i in range(0,len(record)-1):
                if record[i] != '':
                    lis.append(float(record[i]))
            Xstring.append(lis)
            lis=[]
            for i in range(0,len(record)-1):
                if record[i] != '':
                    lis.append(float(record[i]))


            Xstring.append(lis)
            lis=[]
            for i in range(0,len(record)-1):
                if record[i] != '':
                    lis.append(float(record[i]))


            Xstring.append(lis)


traing()
print("=====================================")

print(len(disx),disx)
print(disy)
X=Xstring
y=ystring




from sklearn.model_selection import train_test_split
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size = 0.20, random_state = 0)

from sklearn.preprocessing import StandardScaler
sc = StandardScaler()
X_train = sc.fit_transform(X_train)
X_test = sc.transform(X_test)

from sklearn.naive_bayes import GaussianNB
classifier = GaussianNB()
classifier.fit(X_train, y_train)

y_pred  =  classifier.predict(X_test)

from sklearn.metrics import confusion_matrix,accuracy_score
cm = confusion_matrix(y_test, y_pred)
ac = accuracy_score(y_test,y_pred)

print(cm)

print(ac)
def predictfn(feat):
    res=classifier.predict([feat])
    print(res,"===============")
    return (disclass[res[0]])

# predictfn([104,18,30,23.60301571,60.39647474,6.779832611000002,140.9370415])
