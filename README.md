🔁 SWITCH FROM DEV TO UAT ENVIRONMENT
====================================

1. Trigger the Environment Switch
---------------------------------
- Open Jenkins
- Run the pipeline: `Bigda_website_dev_to_test`

2. Test the UAT Environment
---------------------------
Once the deployment is complete:
- Open the frontend in **UAT**
- Ensure all services are accessible
- Try logging in or registering a user

⚠️ Known Issue:
---------------
If you see the message:  
**"We are sorry... HTTPS required"**

➡️ This means Keycloak is enforcing HTTPS only.

🔧 Solution: Disable HTTPS Enforcement in Keycloak
---------------------------------------------------
1. Connect to the UAT PostgreSQL database:
`sudo -u postgres psql`
`\c siq_auth_db_uat`


2. Run the following SQL to disable HTTPS in the **spring** realm:
`UPDATE realm SET ssl_required = 'NONE' WHERE name = 'spring';`

3. Also disable HTTPS in the **master** realm (if not already done):

`UPDATE realm SET ssl_required = 'NONE' WHERE name = 'master';`


4. Restart Keycloak to apply the changes:
- OR rerun the Jenkins pipeline `Bigda_website_dev_to_test`

✅ ➤ For Gmail, you must create an App Password and use it here if it is still not done.

