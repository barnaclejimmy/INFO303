/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/javascript.js to edit this template
 */

/* global Vue, axios */
var catalogueApi = '//localhost:8080/api/catalogue';
var productApi = ({id}) => `http://localhost:8080/api/catalogue/product/${id}`;

const ctrl = Vue.createApp({

	 data() {
		return {
			catalogue: new Array(),
			product: new Object()
		};
	 },
    mounted() {
		 this.getCatalogue();
    },

    methods: {
		getCatalogue() {
			 axios.get(catalogueApi)
				  .then(response => {
						this.catalogue = response.data;
				  })
				  .catch(error => {
						console.error(error);
						alert("An error occurred - check the console for details.");
				  });
		},
		addProduct() {
			axios.post(catalogueApi, this.product)
				 .then(() => {
					  // update the catalogue
					  this.getCatalogue();
				 })
				 .catch(error => {
					  console.error(error);
					  alert("An error occurred - check the console for details.");
				 });
		},
		getProduct() {
			axios.get(productApi({'id': this.product.id}));
		},
		deleteProduct() {
			axios.delete(productApi({'id': this.product.id}))
			.then(() => {
					  // update the catalogue
					  this.getCatalogue();
				 })
				 .catch(error => {
					  console.error(error);
					  alert("An error occurred - check the console for details.");
				 });;
		},
		updateProduct() {
			axios.put(productApi({'id': this.product.id}), this.product);
		}
  }



});

// mount the page at the <main> tag - this needs to be the last line in the file
ctrl.mount("main");
