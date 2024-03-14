<script setup lang="ts">
</script>

<template>
  <div class="app">
    <nav>
      <ul>
        <li>
          <router-link to="/">Home</router-link>
        </li>
        <li>
        <router-link to="/upload">Upload</router-link>
        </li>
        <li>
          <router-link to="/carousel">Carousel</router-link>
        </li>
      </ul>
    </nav>

    <div id="contentContainer">
      <h1>PDL - L3</h1>
      <router-view />
    </div>
  </div>
</template>

<style>
body {
background: rgb(238,174,202);
background: radial-gradient(circle, rgba(238,174,202,1) 0%, rgba(148,187,233,1) 100%);
}

.app {
  text-align: center;
  font-family: Arial, Helvetica, sans-serif;
  color: #2c3e50;
}

#contentContainer {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.app ul {
  list-style-type: none;
  margin: 0;
  padding: 0;
  overflow: hidden;
  background-color: #333;
  display: flex;
  justify-content: center; /* Centrer les éléments de la liste horizontalement */
}

li {
float: left;
}

li a {
display: block;
color: white;
text-align: center;
padding: 14px 16px;
text-decoration: none;
}

.error {
color: red;
font-weight: bold;
list-style-type: none;
margin-top: 1em;
}
</style>