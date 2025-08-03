import requests
import json
import sys
import os

KEYCLOAK_URL = os.getenv("KEYCLOAK_URL")
REALM = os.getenv("REALM", "master")
ADMIN_USER = os.getenv("ADMIN_USER")
ADMIN_PASS = os.getenv("ADMIN_PASS")

def delete_realm(token, realm_name):
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}"
    headers = {"Authorization": f"Bearer {token}"}
    resp = requests.delete(url, headers=headers)
    if resp.status_code == 204:
        print(f"🗑️ Realm '{realm_name}' supprimé avec succès.")
    elif resp.status_code == 404:
        print(f"ℹ️ Realm '{realm_name}' n'existe pas, rien à supprimer.")
    else:
        print(f"❌ Erreur lors de la suppression de '{realm_name}': {resp.status_code} {resp.text}")


def get_admin_token():
    url = f"{KEYCLOAK_URL}/realms/{REALM}/protocol/openid-connect/token"
    data = {
        "client_id": "admin-cli",
        "username": ADMIN_USER,
        "password": ADMIN_PASS,
        "grant_type": "password"
    }
    resp = requests.post(url, data=data)
    resp.raise_for_status()
    return resp.json()["access_token"]

def check_realm_exists(token, realm_name):
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}"
    headers = {"Authorization": f"Bearer {token}"}
    resp = requests.get(url, headers=headers)
    return resp.status_code == 200

def create_realm(token, realm_json):
    url = f"{KEYCLOAK_URL}/admin/realms"
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    resp = requests.post(url, headers=headers, data=json.dumps(realm_json))
    print("Realm created successfully!" if resp.status_code == 201 else f"Failed to create realm: {resp.status_code} {resp.text}")

def sync_realm_roles(token, realm_name, realm_json):
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/roles"
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    existing_roles = requests.get(url, headers=headers).json()
    existing_role_names = [role['name'] for role in existing_roles]
    for role in realm_json.get("roles", {}).get("realm", []):
        if role["name"] in existing_role_names:
            update_url = f"{url}/{role['name']}"
            requests.put(update_url, headers=headers, data=json.dumps(role))
        else:
            requests.post(url, headers=headers, data=json.dumps(role))

def sync_client_roles(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    for client, roles in realm_json.get("roles", {}).get("client", {}).items():
        url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/clients"
        clients = requests.get(url, headers=headers).json()
        client_id = next((c["id"] for c in clients if c["clientId"] == client), None)
        if client_id:
            for role in roles:
                role_url = f"{url}/{client_id}/roles"
                requests.post(role_url, headers=headers, data=json.dumps(role))

def sync_clients(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/clients"
    existing_clients = requests.get(url, headers=headers).json()
    existing_client_ids = [client["clientId"] for client in existing_clients]
    for client in realm_json.get("clients", []):
        if client["clientId"] not in existing_client_ids:
            requests.post(url, headers=headers, data=json.dumps(client))

def sync_groups(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/groups"
    for group in realm_json.get("groups", []):
        requests.post(url, headers=headers, data=json.dumps(group))

def sync_identity_providers(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/identity-provider/instances"
    for idp in realm_json.get("identityProviders", []):
        requests.post(url, headers=headers, data=json.dumps(idp))

def sync_authentication_flows(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    for flow in realm_json.get("authenticationFlows", []):
        url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/authentication/flows"
        requests.post(url, headers=headers, data=json.dumps(flow))
    for config in realm_json.get("authenticatorConfig", []):
        url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/authentication/config"
        requests.post(url, headers=headers, data=json.dumps(config))

def sync_required_actions(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/authentication/required-actions"
    for action in realm_json.get("requiredActions", []):
        requests.post(url, headers=headers, data=json.dumps(action))

def sync_client_scopes(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/client-scopes"
    for scope in realm_json.get("clientScopes", []):
        requests.post(url, headers=headers, data=json.dumps(scope))

def sync_components(token, realm_name, realm_json):
    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}/components"
    for component in realm_json.get("components", []):
        requests.post(url, headers=headers, data=json.dumps(component))

def sync_smtp_server(token, realm_name, realm_json):
    desired_smtp = realm_json.get("smtpServer")
    if not desired_smtp:
        print("ℹ️ Aucun bloc smtpServer trouvé dans le JSON.")
        return

    headers = {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}
    url = f"{KEYCLOAK_URL}/admin/realms/{realm_name}"

    patch_payload = {"smtpServer": desired_smtp}

    print("🔁 Forcing SMTP server update...")
    update_resp = requests.put(url, headers=headers, data=json.dumps(patch_payload))

    if update_resp.ok:
        print("✅ SMTP Server mis à jour avec succès.")
    else:
        print(f"❌ Échec de mise à jour SMTP: {update_resp.status_code} {update_resp.text}")


def main():
    if len(sys.argv) < 2:
        print("Usage: python import-realms.py <realm_json_1> <realm_json_2> ...")
        sys.exit(1)

    token = get_admin_token()

    for json_path in sys.argv[1:]:
        if not os.path.exists(json_path):
            print(f"❌ Error: JSON file '{json_path}' not found.")
            continue

        with open(json_path, encoding="utf-8") as f:
            realm_data = json.load(f)

        if "realm" not in realm_data:
            print(f"❌ Invalid realm JSON in '{json_path}' (missing 'realm' field). Skipping.")
            continue

        realm_name = realm_data["realm"]
        print(f"\n=== Processing realm: '{realm_name}' from file: {json_path} ===")

        #delete_realm(token, realm_name)
        
        if not check_realm_exists(token, realm_name):
            print("🆕 Realm does not exist. Creating...")
            create_realm(token, realm_data)
        else:
            print("🔁 Realm exists. Synchronizing...")

        sync_realm_roles(token, realm_name, realm_data)
        sync_clients(token, realm_name, realm_data)
        sync_client_roles(token, realm_name, realm_data)
        sync_groups(token, realm_name, realm_data)
        sync_identity_providers(token, realm_name, realm_data)
        sync_authentication_flows(token, realm_name, realm_data)
        sync_required_actions(token, realm_name, realm_data)
        sync_client_scopes(token, realm_name, realm_data)
        sync_components(token, realm_name, realm_data)
        sync_smtp_server(token, realm_name, realm_data)

if __name__ == "__main__":
    main()
