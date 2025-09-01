import agent

def test_session_store():
    agent.SessionStore.save("u","a","r",ttl=2)
    s=agent.SessionStore.get("u"); assert s["accessToken"]=="a"
    agent.SessionStore.delete("u"); assert agent.SessionStore.get("u") is None
