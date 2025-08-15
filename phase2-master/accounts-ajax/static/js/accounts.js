/* global Vue, axios */
var accountsApi = "http://localhost:8082";

const ctrl = Vue.createApp({
    data() {
        return {
            account: new Object()
        };
    },
    methods: {
        createAccount() {
            this.account.email = this.account.email.trim();
            this.account.username = this.account.username.trim();
            this.account.firstName = this.account.firstName.trim();
            this.account.lastName = this.account.lastName.trim();
            if (!this.account.email | !this.account.username | !this.account.firstName | !this.account.lastName) {
                alert('Fields cannot be left blank!');
                return;
            }
            axios.post(accountsApi, this.account)
                    .then(() => {
                        alert("Account created!");
                    })
                    .catch(error => {
                        console.error(error);
                        alert("An error occurred - check the console for details.");
                    });
        }
    }
});

// mount the page at the <main> tag - this needs to be the last line in the file
ctrl.mount("main");
