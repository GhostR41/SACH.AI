import os
from supabase import create_client, Client
from dotenv import load_dotenv

def test_supabase():
    load_dotenv()
    url = os.getenv("SUPABASE_URL")
    key = os.getenv("SUPABASE_ANON_KEY")
    print(f"Testing Supabase client connection to: {url}")
    supabase: Client = create_client(url, key)
    try:
        # Just a simple health check call
        response = supabase.table("_any_table_").select("*").limit(1).execute()
        print("Supabase Client Handshake Success (Request reached Supabase).")
    except Exception as e:
        print(f"Supabase Client Failure: {e}")

if __name__ == "__main__":
    test_supabase()
