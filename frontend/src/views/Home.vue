<template>
  <div class="min-h-screen bg-white">

    <!-- ============================================================ -->
    <!-- 导航栏 -->
    <!-- ============================================================ -->
    <nav class="bg-white border-b border-gray-100 sticky top-0 z-50">
      <div class="max-w-6xl mx-auto px-4">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center space-x-2">
            <span class="text-2xl">📋</span>
            <span class="text-lg font-bold text-gray-800">简历助手</span>
          </div>
          <div class="flex items-center space-x-4">
            <a href="#features" class="text-gray-500 hover:text-gray-800 text-sm">核心特性</a>
            <a href="#pricing" class="text-gray-500 hover:text-gray-800 text-sm">价格方案</a>
            <button @click="$router.push('/login')"
                    class="px-4 py-2 text-sm border border-gray-300 rounded-lg text-gray-600 hover:bg-gray-50 transition-colors">
              登录
            </button>
            <button @click="$router.push('/login')"
                    class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors">
              免费开始
            </button>
          </div>
        </div>
      </div>
    </nav>

    <!-- ============================================================ -->
    <!-- Hero 区 -->
    <!-- ============================================================ -->
    <section class="relative overflow-hidden bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50 py-20 px-4">
      <!-- 背景装饰圆 -->
      <div class="absolute -top-20 -right-20 w-96 h-96 bg-blue-100 rounded-full opacity-50 blur-3xl"></div>
      <div class="absolute -bottom-20 -left-20 w-80 h-80 bg-purple-100 rounded-full opacity-50 blur-3xl"></div>

      <div class="max-w-4xl mx-auto text-center relative">
        <div class="inline-flex items-center space-x-2 bg-blue-50 border border-blue-200 text-blue-700 text-sm px-4 py-1.5 rounded-full mb-6">
          <span>🚀</span>
          <span>已帮助 10,000+ 用户提升面试通过率</span>
        </div>
        <h1 class="text-4xl md:text-5xl font-bold text-gray-900 leading-tight mb-6">
          AI 驱动的<br>
          <span class="text-blue-600">智能简历优化平台</span>
        </h1>
        <p class="text-lg text-gray-600 mb-8 max-w-2xl mx-auto leading-relaxed">
          上传简历，AI 自动解析内容 · 智能优化表述 · 预测面试高频问题 · 生成标准回答建议。
          一站式提升你的职场竞争力。
        </p>
        <div class="flex flex-col sm:flex-row items-center justify-center space-y-4 sm:space-y-0 sm:space-x-4">
          <button @click="$router.push('/login')"
                  class="px-8 py-3.5 bg-blue-600 text-white font-medium rounded-xl hover:bg-blue-700 transition-all shadow-lg shadow-blue-200 text-base w-full sm:w-auto">
            立即免费使用 →
          </button>
          <button @click="scrollTo('#features')"
                  class="px-8 py-3.5 border border-gray-300 text-gray-700 font-medium rounded-xl hover:bg-white transition-all text-base w-full sm:w-auto">
            了解更多
          </button>
        </div>
        <div class="mt-10 flex items-center justify-center space-x-8 text-sm text-gray-500">
          <span class="flex items-center space-x-1.5">
            <span class="w-2 h-2 bg-green-500 rounded-full"></span>
            <span>永久免费基础版</span>
          </span>
          <span class="flex items-center space-x-1.5">
            <span class="w-2 h-2 bg-green-500 rounded-full"></span>
            <span>3分钟快速上手</span>
          </span>
          <span class="flex items-center space-x-1.5">
            <span class="w-2 h-2 bg-green-500 rounded-full"></span>
            <span>数据安全加密</span>
          </span>
        </div>

        <!-- 产品截图预览 -->
        <div class="mt-14 max-w-3xl mx-auto">
          <div class="bg-white rounded-2xl shadow-2xl shadow-gray-200 overflow-hidden border border-gray-200">
            <div class="bg-gray-100 px-4 py-3 flex items-center space-x-2 border-b border-gray-200">
              <div class="w-3 h-3 rounded-full bg-red-400"></div>
              <div class="w-3 h-3 rounded-full bg-yellow-400"></div>
              <div class="w-3 h-3 rounded-full bg-green-400"></div>
              <div class="flex-1 text-center text-xs text-gray-400">resume-builder.app</div>
            </div>
            <div class="bg-gradient-to-br from-blue-50 to-indigo-50 p-6 min-h-48 flex items-center justify-center">
              <div class="text-center">
                <p class="text-5xl mb-3">📄</p>
                <p class="text-gray-500 text-sm">智能简历 · AI 优化 · 面试预测</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ============================================================ -->
    <!-- 核心特性 -->
    <!-- ============================================================ -->
    <section id="features" class="py-20 px-4 bg-white">
      <div class="max-w-5xl mx-auto">
        <div class="text-center mb-14">
          <p class="text-blue-600 font-medium text-sm uppercase tracking-wider mb-2">核心特性</p>
          <h2 class="text-3xl font-bold text-gray-900 mb-4">为什么选择简历助手？</h2>
          <p class="text-gray-500 max-w-xl mx-auto">从简历制作到面试准备，一站式覆盖求职全流程</p>
        </div>

        <div class="grid md:grid-cols-3 gap-6">

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-blue-50 transition-all group">
            <div class="w-12 h-12 bg-blue-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-blue-100 transition-colors">
              <span class="text-2xl">🤖</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">AI 智能解析</h3>
            <p class="text-gray-500 text-sm leading-relaxed">上传任意 PDF 简历，AI 自动识别结构化信息，提取关键经历和技能，数据不留存。</p>
          </div>

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-purple-50 transition-all group">
            <div class="w-12 h-12 bg-purple-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-purple-100 transition-colors">
              <span class="text-2xl">✨</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">简历智能优化</h3>
            <p class="text-gray-500 text-sm leading-relaxed">基于 DeepSeek 大模型，自动优化简历表述，强化关键词，提升简历通过率。</p>
          </div>

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-green-50 transition-all group">
            <div class="w-12 h-12 bg-green-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-green-100 transition-colors">
              <span class="text-2xl">🎯</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">面试问题预测</h3>
            <p class="text-gray-500 text-sm leading-relaxed">根据简历内容，AI 预测目标岗位的高频面试问题，提前准备，从容应对。</p>
          </div>

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-orange-50 transition-all group">
            <div class="w-12 h-12 bg-orange-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-orange-100 transition-colors">
              <span class="text-2xl">💬</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">标准回答建议</h3>
            <p class="text-gray-500 text-sm leading-relaxed">为每个预测问题生成结构化参考答案，帮助你展现最佳表达能力。</p>
          </div>

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-teal-50 transition-all group">
            <div class="w-12 h-12 bg-teal-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-teal-100 transition-colors">
              <span class="text-2xl">📊</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">简历健康诊断</h3>
            <p class="text-gray-500 text-sm leading-relaxed">多维度评分（结构完整、关键词密度、表达力度），给出针对性优化建议。</p>
          </div>

          <div class="p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-lg hover:shadow-pink-50 transition-all group">
            <div class="w-12 h-12 bg-pink-50 rounded-xl flex items-center justify-center mb-4 group-hover:bg-pink-100 transition-colors">
              <span class="text-2xl">📤</span>
            </div>
            <h3 class="font-semibold text-gray-900 mb-2">一键分享</h3>
            <p class="text-gray-500 text-sm leading-relaxed">生成加密链接，随时分享给招聘方或朋友，保护隐私安全。</p>
          </div>

        </div>
      </div>
    </section>

    <!-- ============================================================ -->
    <!-- 使用流程 -->
    <!-- ============================================================ -->
    <section class="py-20 px-4 bg-gray-50">
      <div class="max-w-4xl mx-auto">
        <div class="text-center mb-14">
          <p class="text-blue-600 font-medium text-sm uppercase tracking-wider mb-2">简单三步</p>
          <h2 class="text-3xl font-bold text-gray-900 mb-4">开始你的求职之旅</h2>
        </div>
        <div class="grid md:grid-cols-3 gap-8">
          <div class="text-center">
            <div class="w-14 h-14 bg-blue-100 rounded-2xl flex items-center justify-center mx-auto mb-4 text-2xl font-bold text-blue-600">1</div>
            <h3 class="font-semibold text-gray-900 mb-2">注册 & 上传</h3>
            <p class="text-gray-500 text-sm leading-relaxed">30秒注册账号，上传你的 PDF 简历或手动填写信息。</p>
          </div>
          <div class="text-center">
            <div class="w-14 h-14 bg-purple-100 rounded-2xl flex items-center justify-center mx-auto mb-4 text-2xl font-bold text-purple-600">2</div>
            <h3 class="font-semibold text-gray-900 mb-2">AI 分析 & 优化</h3>
            <p class="text-gray-500 text-sm leading-relaxed">AI 解析简历内容，一键优化表述，生成面试预测问题。</p>
          </div>
          <div class="text-center">
            <div class="w-14 h-14 bg-green-100 rounded-2xl flex items-center justify-center mx-auto mb-4 text-2xl font-bold text-green-600">3</div>
            <h3 class="font-semibold text-gray-900 mb-2">导出 & 投递</h3>
            <p class="text-gray-500 text-sm leading-relaxed">下载优化后的简历，自定义模板，一键投递目标岗位。</p>
          </div>
        </div>
      </div>
    </section>

    <!-- ============================================================ -->
    <!-- 价格方案 -->
    <!-- ============================================================ -->
    <section id="pricing" class="py-20 px-4 bg-white">
      <div class="max-w-4xl mx-auto">
        <div class="text-center mb-14">
          <p class="text-blue-600 font-medium text-sm uppercase tracking-wider mb-2">价格透明</p>
          <h2 class="text-3xl font-bold text-gray-900 mb-4">选择适合你的方案</h2>
          <p class="text-gray-500">所有方案均无需信用卡，随时可升级或降级</p>
        </div>

        <div class="grid md:grid-cols-3 gap-6">

          <!-- 免费版 -->
          <div class="p-6 rounded-2xl border border-gray-200 bg-white">
            <div class="mb-6">
              <h3 class="font-semibold text-gray-900 mb-1">免费版</h3>
              <div class="flex items-baseline space-x-1">
                <span class="text-3xl font-bold text-gray-900">¥0</span>
                <span class="text-gray-400 text-sm">/永久</span>
              </div>
              <p class="text-gray-400 text-sm mt-2">适合初次求职者</p>
            </div>
            <ul class="space-y-3 mb-6">
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>最多 3 份简历</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>PDF 上传与解析</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>简历健康诊断</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>5 次 AI 优化/月</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-400">
                <span class="mt-0.5">✗</span>
                <span>面试问题预测</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-400">
                <span class="mt-0.5">✗</span>
                <span>PDF 附件存储</span>
              </li>
            </ul>
            <button @click="$router.push('/login')"
                    class="w-full py-2.5 border border-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-50 transition-colors text-sm">
              免费开始
            </button>
          </div>

          <!-- 专业版 -->
          <div class="relative p-6 rounded-2xl border-2 border-blue-500 bg-blue-50 shadow-lg shadow-blue-100">
            <div class="absolute -top-3 left-1/2 -translate-x-1/2">
              <span class="bg-blue-600 text-white text-xs font-medium px-3 py-1 rounded-full">最受欢迎</span>
            </div>
            <div class="mb-6 mt-2">
              <h3 class="font-semibold text-gray-900 mb-1">专业版</h3>
              <div class="flex items-baseline space-x-1">
                <span class="text-3xl font-bold text-gray-900">¥49</span>
                <span class="text-gray-400 text-sm">/月</span>
              </div>
              <p class="text-gray-400 text-sm mt-2">适合认真求职者</p>
            </div>
            <ul class="space-y-3 mb-6">
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>无限简历份数</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>无限次 AI 优化</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>面试问题预测</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>PDF 附件存储（5GB）</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>标准回答建议</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-700">
                <span class="text-blue-600 mt-0.5">✓</span>
                <span>优先客服支持</span>
              </li>
            </ul>
            <button @click="$router.push('/login')"
                    class="w-full py-2.5 bg-blue-600 text-white font-medium rounded-lg hover:bg-blue-700 transition-colors text-sm">
              立即升级
            </button>
          </div>

          <!-- 企业版 -->
          <div class="p-6 rounded-2xl border border-gray-200 bg-white">
            <div class="mb-6">
              <h3 class="font-semibold text-gray-900 mb-1">企业版</h3>
              <div class="flex items-baseline space-x-1">
                <span class="text-3xl font-bold text-gray-900">¥299</span>
                <span class="text-gray-400 text-sm">/月</span>
              </div>
              <p class="text-gray-400 text-sm mt-2">适合 HR / 猎头 / 团队</p>
            </div>
            <ul class="space-y-3 mb-6">
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>专业版全部功能</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>团队协作（10席位）</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>自定义简历模板</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>API 接口访问</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>专属客户成功经理</span>
              </li>
              <li class="flex items-start space-x-2 text-sm text-gray-600">
                <span class="text-green-500 mt-0.5">✓</span>
                <span>SLA 99.9% 保障</span>
              </li>
            </ul>
            <button @click="$router.push('/login')"
                    class="w-full py-2.5 border border-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-50 transition-colors text-sm">
              联系销售
            </button>
          </div>

        </div>
      </div>
    </section>

    <!-- ============================================================ -->
    <!-- CTA 行动号召 -->
    <!-- ============================================================ -->
    <section class="py-16 px-4 bg-gradient-to-r from-blue-600 to-indigo-600">
      <div class="max-w-3xl mx-auto text-center">
        <h2 class="text-2xl font-bold text-white mb-4">准备好提升你的求职竞争力了吗？</h2>
        <p class="text-blue-100 mb-8">3分钟完成注册，立即开始优化你的简历</p>
        <button @click="$router.push('/login')"
                class="px-8 py-3.5 bg-white text-blue-600 font-semibold rounded-xl hover:bg-blue-50 transition-colors shadow-lg">
          免费注册 →
        </button>
      </div>
    </section>

    <!-- ============================================================ -->
    <!-- 页脚 -->
    <!-- ============================================================ -->
    <footer class="bg-gray-900 text-gray-400 py-12 px-4">
      <div class="max-w-5xl mx-auto">
        <div class="grid md:grid-cols-4 gap-8 mb-8">
          <div>
            <div class="flex items-center space-x-2 mb-4">
              <span class="text-xl">📋</span>
              <span class="font-semibold text-white">简历助手</span>
            </div>
            <p class="text-sm leading-relaxed">AI 驱动的智能简历优化平台，助你在求职路上脱颖而出。</p>
          </div>
          <div>
            <h4 class="font-medium text-white mb-3 text-sm">产品</h4>
            <ul class="space-y-2 text-sm">
              <li><a href="#features" class="hover:text-white transition-colors">核心特性</a></li>
              <li><a href="#pricing" class="hover:text-white transition-colors">价格方案</a></li>
              <li><router-link to="/dashboard" class="hover:text-white transition-colors">在线使用</router-link></li>
            </ul>
          </div>
          <div>
            <h4 class="font-medium text-white mb-3 text-sm">支持</h4>
            <ul class="space-y-2 text-sm">
              <li><span class="hover:text-white transition-colors cursor-pointer">帮助中心</span></li>
              <li><span class="hover:text-white transition-colors cursor-pointer">使用教程</span></li>
              <li><span class="hover:text-white transition-colors cursor-pointer">联系我们</span></li>
            </ul>
          </div>
          <div>
            <h4 class="font-medium text-white mb-3 text-sm">法律</h4>
            <ul class="space-y-2 text-sm">
              <li><span class="hover:text-white transition-colors cursor-pointer">隐私政策</span></li>
              <li><span class="hover:text-white transition-colors cursor-pointer">服务条款</span></li>
            </ul>
          </div>
        </div>
        <div class="border-t border-gray-800 pt-8 text-sm text-center">
          <p>© 2026 简历助手 · 保留所有权利</p>
        </div>
      </div>
    </footer>

  </div>
</template>

<script setup>
function scrollTo(selector) {
  document.querySelector(selector)?.scrollIntoView({ behavior: 'smooth' })
}
</script>
