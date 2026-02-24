<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted } from 'vue'
import type { HouseViewDevice } from '@/api/device'

const props = defineProps<{
  device: HouseViewDevice
}>()

const emit = defineEmits<{
  (e: 'click', event: MouseEvent): void
  (e: 'config'): void
  (e: 'hover', isHovered: boolean, event: PointerEvent): void
}>()

const isHovered = ref(false)
const pulseTime = ref(0)
let pulseAnimation: number | null = null

onMounted(() => {
  if (props.device.status === 'Alert') {
    const animate = () => {
      pulseTime.value = (Date.now() % 1000) / 1000
      pulseAnimation = requestAnimationFrame(animate)
    }
    pulseAnimation = requestAnimationFrame(animate)
  }
})

onUnmounted(() => {
  if (pulseAnimation) {
    cancelAnimationFrame(pulseAnimation)
  }
})

const position = computed(() => {
  const x = props.device.positionX ?? 0
  const y = props.device.positionY ?? 1.5
  const z = props.device.positionZ ?? 0
  return [x, y, z]
})

const statusConfig = computed(() => {
  const configs: Record<string, { 
    color: string
    emissive: string
    emissiveIntensity: number
    opacity: number
  }> = {
    Online: { 
      color: '#10b981', 
      emissive: '#10b981',
      emissiveIntensity: 2.0,
      opacity: 1
    },
    Offline: { 
      color: '#64748b', 
      emissive: '#64748b',
      emissiveIntensity: 0.5,
      opacity: 0.7
    },
    Alert: { 
      color: '#ef4444', 
      emissive: '#ef4444',
      emissiveIntensity: 3.0,
      opacity: 1
    }
  }
  return configs[props.device.status] || configs.Offline
})

const pulseIntensity = computed(() => {
  if (props.device.status !== 'Alert') return statusConfig.value.emissiveIntensity
  const pulse = Math.sin(pulseTime.value * Math.PI * 2) * 0.5 + 0.5
  return statusConfig.value.emissiveIntensity * (0.7 + pulse * 0.6)
})

const scale = computed(() => isHovered.value ? 1.4 : 1)

const typeCode = computed(() => props.device.typeCode || 'default')

const handlePointerEnter = (event: any) => {
  isHovered.value = true
  const domEvent = event?.intersection?.event?.native || event?.native || event
  emit('hover', true, domEvent)
}

const handlePointerMove = (event: any) => {
  if (isHovered.value) {
    const domEvent = event?.intersection?.event?.native || event?.native || event
    emit('hover', true, domEvent)
  }
}

const handlePointerLeave = () => {
  isHovered.value = false
  emit('hover', false)
}
</script>

<template>
  <TresGroup
    :position="position"
    :scale="scale"
    :opacity="statusConfig.opacity"
    @pointerenter="handlePointerEnter"
    @pointermove="handlePointerMove"
    @pointerleave="handlePointerLeave"
    @click="($event) => emit('click', $event)"
  >
    <TresGroup :opacity="statusConfig.opacity">
      <TresMesh :position="[0, -0.05, 0]" receive-shadow>
        <TresCylinderGeometry :args="[0.35, 0.4, 0.08, 24]" />
        <TresMeshStandardMaterial 
          :color="statusConfig.color"
          :opacity="0.4"
          :transparent="true"
        />
      </TresMesh>

      <template v-if="typeCode === 'temperature'">
        <TresMesh :position="[0, 0.2, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.1, 0.15, 0.5, 24]" />
          <TresMeshStandardMaterial color="#1e293b" :metalness="0.8" :roughness="0.2" />
        </TresMesh>
        <TresMesh :position="[0, 0.5, 0]" cast-shadow>
          <TresSphereGeometry :args="[0.15, 24, 24]" />
          <TresMeshStandardMaterial color="#ef4444" :metalness="0.6" :roughness="0.3" />
        </TresMesh>
      </template>

      <template v-else-if="typeCode === 'humidity'">
        <TresMesh :position="[0, 0.15, 0]" cast-shadow>
          <TresSphereGeometry :args="[0.2, 24, 16, 0, Math.PI * 2, 0, Math.PI * 0.6]" />
          <TresMeshStandardMaterial color="#3b82f6" :metalness="0.5" :roughness="0.3" />
        </TresMesh>
        <TresMesh :position="[0, 0.35, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.12, 0.2, 0.2, 24]" />
          <TresMeshStandardMaterial color="#3b82f6" :metalness="0.5" :roughness="0.3" />
        </TresMesh>
      </template>

      <template v-else-if="typeCode === 'door'">
        <TresMesh :position="[0, 0.25, 0]" cast-shadow>
          <TresBoxGeometry :args="[0.3, 0.5, 0.05]" />
          <TresMeshStandardMaterial color="#1e293b" :metalness="0.7" :roughness="0.3" />
        </TresMesh>
        <TresMesh :position="[0.08, 0.25, 0.03]" cast-shadow>
          <TresSphereGeometry :args="[0.03, 16, 16]" />
          <TresMeshStandardMaterial color="#64748b" :metalness="0.9" :roughness="0.1" />
        </TresMesh>
      </template>

      <template v-else-if="typeCode === 'window'">
        <TresMesh :position="[0, 0.25, 0]" cast-shadow>
          <TresBoxGeometry :args="[0.35, 0.35, 0.04]" />
          <TresMeshStandardMaterial color="#1e293b" :metalness="0.7" :roughness="0.3" />
        </TresMesh>
        <TresMesh :position="[0, 0.25, 0.025]" cast-shadow>
          <TresBoxGeometry :args="[0.32, 0.01, 0.01]" />
          <TresMeshStandardMaterial color="#475569" />
        </TresMesh>
        <TresMesh :position="[0, 0.25, 0.025]" rotation-z="Math.PI / 2" cast-shadow>
          <TresBoxGeometry :args="[0.32, 0.01, 0.01]" />
          <TresMeshStandardMaterial color="#475569" />
        </TresMesh>
      </template>

      <template v-else-if="typeCode === 'smoke'">
        <TresMesh :position="[0, 0.1, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.25, 0.25, 0.15, 24]" />
          <TresMeshStandardMaterial color="#f8fafc" :metalness="0.3" :roughness="0.7" />
        </TresMesh>
        <TresMesh :position="[0, 0.18, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.2, 0.25, 0.08, 24]" />
          <TresMeshStandardMaterial color="#e2e8f0" :metalness="0.3" :roughness="0.7" />
        </TresMesh>
      </template>

      <template v-else-if="typeCode === 'motion'">
        <TresMesh :position="[0, 0.15, 0]" cast-shadow>
          <TresSphereGeometry :args="[0.12, 24, 24]" />
          <TresMeshStandardMaterial color="#1e293b" :metalness="0.8" :roughness="0.2" />
        </TresMesh>
        <TresMesh v-if="isHovered" :position="[0, 0.15, 0]">
          <TresRingGeometry :args="[0.2, 0.25, 32]" />
          <TresMeshBasicMaterial :color="statusConfig.color" :opacity="0.5" :transparent="true" />
        </TresMesh>
      </template>

      <template v-else>
        <TresMesh :position="[0, 0.25, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.15, 0.2, 0.45, 24]" />
          <TresMeshStandardMaterial color="#1e293b" :metalness="0.8" :roughness="0.2" />
        </TresMesh>
        <TresMesh :position="[0, 0.5, 0]" cast-shadow>
          <TresCylinderGeometry :args="[0.15, 0.15, 0.05, 24]" />
          <TresMeshStandardMaterial color="#334155" :metalness="0.9" :roughness="0.1" />
        </TresMesh>
      </template>

      <TresMesh :position="[0, typeCode === 'smoke' ? 0.25 : (typeCode === 'temperature' ? 0.65 : 0.55), 0]">
        <TresSphereGeometry :args="[0.1, 24, 24]" />
        <TresMeshStandardMaterial 
          :color="statusConfig.color"
          :emissive="statusConfig.emissive"
          :emissive-intensity="isHovered ? pulseIntensity * 1.5 : pulseIntensity"
        />
      </TresMesh>

      <TresMesh 
        v-if="isHovered"
        :position="[0, 0.01, 0]"
        :rotation="[-Math.PI / 2, 0, 0]"
      >
        <TresRingGeometry :args="[0.35, 0.45, 48]" />
        <TresMeshBasicMaterial 
          :color="statusConfig.color"
          :opacity="0.6"
          :transparent="true"
        />
      </TresMesh>

      <TresMesh 
        v-if="isHovered"
        :position="[0, 0.01, 0]"
        :rotation="[-Math.PI / 2, 0, 0]"
      >
        <TresRingGeometry :args="[0.5, 0.55, 48]" />
        <TresMeshBasicMaterial 
          :color="statusConfig.color"
          :opacity="0.3"
          :transparent="true"
        />
      </TresMesh>
    </TresGroup>
  </TresGroup>
</template>
