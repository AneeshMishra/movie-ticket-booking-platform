import redis, json, requests
from langchain_openai import ChatOpenAI
from langchain.agents import initialize_agent, AgentType
from langchain.tools import tool

BASE_URL = "http://backend:8080"
r = redis.Redis(host="redis", port=6379, decode_responses=True)

class SessionStore:
    @staticmethod
    def save(username, at, rt="dummy-refresh", ttl=604800):
        r.setex(f"session:{username}", ttl, json.dumps({"accessToken": at,"refreshToken": rt}))
    @staticmethod
    def get(username):
        d=r.get(f"session:{username}"); return json.loads(d) if d else None
    @staticmethod
    def delete(username): r.delete(f"session:{username}")

def login_user(username,password):
    resp=requests.post(f"{BASE_URL}/auth/login",json={"username":username,"password":password})
    if resp.ok:
        at=resp.json().get("accessToken")
        SessionStore.save(username,at)
        return f"Logged in {username}"
    return f"Fail {resp.status_code}"

def logout_user(username):
    SessionStore.delete(username); return f"Logged out {username}"

def headers(username):
    s=SessionStore.get(username); return {"Authorization": f"Bearer {s['accessToken']}"} if s else {}

@tool
def login(username:str,password:str)->str: return login_user(username,password)
@tool
def logout(username:str)->str: return logout_user(username)
@tool
def search_shows(username:str,movie:str)->str:
    resp=requests.get(f"{BASE_URL}/api/shows",params={"movie":movie},headers=headers(username))
    return resp.text

llm=ChatOpenAI(model="gpt-4",temperature=0)
tools=[login,logout,search_shows]
agent=initialize_agent(tools,llm,agent=AgentType.ZERO_SHOT_REACT_DESCRIPTION,verbose=True)

if __name__=="__main__":
    print(agent.run("Login with username aneesh and password mypass"))
