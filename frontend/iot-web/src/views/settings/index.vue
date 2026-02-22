<template>
  <div class="space-y-6">
    <div class="glass-card p-6">
      <h3 class="text-lg font-medium text-white mb-6">系统设置</h3>
      
      <div class="space-y-6">
        <div>
          <h4 class="text-sm font-medium text-iot-muted mb-4">基本设置</h4>
          <div class="space-y-4">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-white">系统名称</p>
                <p class="text-sm text-iot-muted">显示在系统标题和Logo旁边</p>
              </div>
              <input type="text" value="IoT Platform" class="px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white w-64" />
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <p class="text-white">数据保留天数</p>
                <p class="text-sm text-iot-muted">时序数据保留的天数</p>
              </div>
              <input type="number" value="30" class="px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white w-64" />
            </div>
          </div>
        </div>

        <div class="pt-6 border-t border-iot-border">
          <h4 class="text-sm font-medium text-iot-muted mb-4">通知设置</h4>
          <div class="space-y-4">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-white">邮件通知</p>
                <p class="text-sm text-iot-muted">启用邮件告警通知</p>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input type="checkbox" checked class="sr-only peer">
                <div class="w-11 h-6 bg-iot-border peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-iot-primary"></div>
              </label>
            </div>
            
            <div class="flex items-center justify-between">
              <div>
                <p class="text-white">短信通知</p>
                <p class="text-sm text-iot-muted">启用短信告警通知</p>
              </div>
              <label class="relative inline-flex items-center cursor-pointer">
                <input type="checkbox" class="sr-only peer">
                <div class="w-11 h-6 bg-iot-border peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-iot-primary"></div>
              </label>
            </div>
          </div>
        </div>

        <div class="pt-6 border-t border-iot-border flex justify-end">
          <button class="px-6 py-2 iot-gradient text-white rounded-lg hover:opacity-90">保存设置</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>
