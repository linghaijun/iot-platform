<script setup lang="ts">
import { ref } from 'vue'

const wallOpacity = ref(0.4)
const houseWidth = 40
const houseDepth = 32
const houseHeight = 4
const wallThickness = 0.15

const zones = [
  { name: '客厅', nameEn: 'Living', x: 10, z: 8, width: 16, depth: 12, color: '#06b6d4' },
  { name: '卧室', nameEn: 'Bedroom', x: -10, z: 8, width: 16, depth: 12, color: '#8b5cf6' },
  { name: '厨房', nameEn: 'Kitchen', x: 10, z: -8, width: 16, depth: 12, color: '#f59e0b' },
  { name: '卫生间', nameEn: 'Bathroom', x: -10, z: -8, width: 16, depth: 12, color: '#3b82f6' }
]

defineExpose({
  zones
})
</script>

<template>
  <TresGroup>
    <!-- Floor -->
    <TresMesh :position="[0, 0, 0]" receive-shadow>
      <TresBoxGeometry :args="[houseWidth, 0.1, houseDepth]" />
      <TresMeshStandardMaterial color="#2a3f5f" />
    </TresMesh>

    <!-- Floor Grid -->
    <TresGridHelper
      :args="[Math.max(houseWidth, houseDepth), Math.max(houseWidth, houseDepth) / 4, '#3d5a80', '#1e3a5f']"
      :position="[0, 0.02, 0]"
    />

    <!-- Zone Floor Highlights -->
    <TresGroup 
      v-for="zone in zones" 
      :key="zone.name"
    >
      <TresMesh 
        :position="[zone.x, 0.03, zone.z]" 
        receive-shadow
      >
        <TresBoxGeometry :args="[zone.width, 0.02, zone.depth]" />
        <TresMeshStandardMaterial :color="zone.color" :opacity="0.35" :transparent="true" />
      </TresMesh>
    </TresGroup>

    <!-- Back Wall -->
    <TresMesh :position="[0, houseHeight / 2, -houseDepth / 2]" cast-shadow>
      <TresBoxGeometry :args="[houseWidth, houseHeight, wallThickness]" />
      <TresMeshStandardMaterial 
        color="#4a90a4" 
        :opacity="wallOpacity"
        :transparent="true"
      />
    </TresMesh>

    <!-- Left Wall -->
    <TresMesh :position="[-houseWidth / 2, houseHeight / 2, 0]" cast-shadow>
      <TresBoxGeometry :args="[wallThickness, houseHeight, houseDepth]" />
      <TresMeshStandardMaterial 
        color="#5aa0b4" 
        :opacity="wallOpacity"
        :transparent="true"
      />
    </TresMesh>

    <!-- Right Wall -->
    <TresMesh :position="[houseWidth / 2, houseHeight / 2, 0]" cast-shadow>
      <TresBoxGeometry :args="[wallThickness, houseHeight, houseDepth]" />
      <TresMeshStandardMaterial 
        color="#5aa0b4" 
        :opacity="wallOpacity"
        :transparent="true"
      />
    </TresMesh>

    <!-- Front Wall Left Part -->
    <TresMesh :position="[-houseWidth / 4 - 2, houseHeight / 2, houseDepth / 2]" cast-shadow>
      <TresBoxGeometry :args="[houseWidth / 2 - 4, houseHeight, wallThickness]" />
      <TresMeshStandardMaterial 
        color="#4a90a4" 
        :opacity="wallOpacity"
        :transparent="true"
      />
    </TresMesh>

    <!-- Front Wall Right Part -->
    <TresMesh :position="[houseWidth / 4 + 2, houseHeight / 2, houseDepth / 2]" cast-shadow>
      <TresBoxGeometry :args="[houseWidth / 2 - 4, houseHeight, wallThickness]" />
      <TresMeshStandardMaterial 
        color="#4a90a4" 
        :opacity="wallOpacity"
        :transparent="true"
      />
    </TresMesh>

    <!-- Door Frame -->
    <TresMesh :position="[0, 1.2, houseDepth / 2]" cast-shadow>
      <TresBoxGeometry :args="[3, 2.5, wallThickness + 0.05]" />
      <TresMeshStandardMaterial color="#6b8e9f" />
    </TresMesh>

    <!-- Door Top -->
    <TresMesh :position="[0, 2.6, houseDepth / 2]" cast-shadow>
      <TresBoxGeometry :args="[3.2, 0.3, wallThickness]" />
      <TresMeshStandardMaterial color="#5a7e8f" />
    </TresMesh>

    <!-- Interior Divider Wall (Horizontal) -->
    <TresMesh :position="[0, houseHeight / 2, 0]" cast-shadow>
      <TresBoxGeometry :args="[houseWidth, houseHeight, wallThickness]" />
      <TresMeshStandardMaterial 
        color="#4a85a0" 
        :opacity="wallOpacity * 0.8"
        :transparent="true"
      />
    </TresMesh>

    <!-- Interior Divider Wall (Vertical) -->
    <TresMesh :position="[0, houseHeight / 2, 0]" cast-shadow>
      <TresBoxGeometry :args="[wallThickness, houseHeight, houseDepth]" />
      <TresMeshStandardMaterial 
        color="#4a85a0" 
        :opacity="wallOpacity * 0.8"
        :transparent="true"
      />
    </TresMesh>

    <!-- Wall Edge Lines for better visibility -->
    <TresLine :positions="[[-houseWidth/2, 0, -houseDepth/2], [-houseWidth/2, houseHeight, -houseDepth/2]]">
      <TresLineBasicMaterial color="#6ec6e6" :opacity="0.5" :transparent="true" />
    </TresLine>
    <TresLine :positions="[[houseWidth/2, 0, -houseDepth/2], [houseWidth/2, houseHeight, -houseDepth/2]]">
      <TresLineBasicMaterial color="#6ec6e6" :opacity="0.5" :transparent="true" />
    </TresLine>
    <TresLine :positions="[[houseWidth/2, 0, houseDepth/2], [houseWidth/2, houseHeight, houseDepth/2]]">
      <TresLineBasicMaterial color="#6ec6e6" :opacity="0.5" :transparent="true" />
    </TresLine>
    <TresLine :positions="[[-houseWidth/2, 0, houseDepth/2], [-houseWidth/2, houseHeight, houseDepth/2]]">
      <TresLineBasicMaterial color="#6ec6e6" :opacity="0.5" :transparent="true" />
    </TresLine>
  </TresGroup>
</template>
