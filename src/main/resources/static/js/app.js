const { createApp, ref, reactive, onMounted } = Vue;

createApp({
    setup() {

        // 页面加载时，先检查有没有 Token
        const checkLoginStatus = () => {
            const token = localStorage.getItem('token');
            if (!token) {
                // 如果没有 Token，直接踢回登录页
                window.location.href = '/api/login.html';
                return false;
            }
            return true;
        };

        // 在 onMounted 里调用它
        onMounted(() => {
            if (checkLoginStatus()) {
                loadDiaries(); // 只有登录了才加载列表

                setTimeout(() => {
                    initChart();
                }, 100);
            }
        });

        // ===== 状态数据 =====
        const diaries = ref([]);
        const isModalOpen = ref(false);
        const isEdit = ref(false);
        const searchKeyword = ref('');
        const searchMood = ref('');
        const formData = reactive({ id: null, title: '', content: '', mood: '' });

        // ===== 核心方法 =====

        // 1. 获取列表
        const loadDiaries = async () => {
            let url = '/api/diary/list?pageNum=1&pageSize=20';
            if (searchKeyword.value) url += `&keyword=${encodeURIComponent(searchKeyword.value)}`;
            if (searchMood.value) url += `&mood=${encodeURIComponent(searchMood.value)}`;

            const token = localStorage.getItem('token');
            try {
                const res = await fetch(url, { headers: { 'Authorization': 'Bearer ' + token } });
                const data = await res.json();
                if (data.code === 200) {
                    diaries.value = data.data.records;
                }
                if (res.status === 401) { // 或者 data.code === 401
                    localStorage.removeItem('token');
                    showToast('登录已过期，请重新登录', 2000);
                    setTimeout(() => {
                        window.location.href = '/api/login.html';
                    }, 1000);
                    return;
                }
            } catch (error) {
                console.error("加载失败", error);
            }
        };

        // 2. 打开新增弹窗
        const openAddModal = () => {
            isEdit.value = false;
            formData.id = null;
            formData.title = '';
            formData.content = '';
            formData.mood = '';
            isModalOpen.value = true;
        };

        // 3. 打开编辑弹窗
        const openEditModal = async (id) => { // 👈 注意传 id
            const res = await fetch(`/api/diary/${id}`, { // 👈 请求后端
                method: 'GET',
                headers: { 'Authorization': 'Bearer ' + localStorage.getItem('token') }
            });
            const data = await res.json();

            if (data.code === 200) {
                formData.id = data.data.id;
                formData.title = data.data.title;
                formData.content = data.data.content;
                formData.mood = data.data.mood;
                isModalOpen.value = true; // 拿到数据后再打开弹窗
            }
        }

        // 4. 保存（新增/编辑）
        const saveDiary = async () => {
            if (!formData.title || !formData.content) return alert('标题和内容不能为空');

            const method = isEdit.value ? 'PUT' : 'POST';
            const url = isEdit.value ? '/api/diary/update' : '/api/diary/add';

            const token = localStorage.getItem('token');
            const res = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': 'Bearer ' + token
                },
                body: JSON.stringify(formData)
            });
            const data = await res.json();
            if (data.code === 200) {
                showToast(isEdit.value ? '修改成功' : '新增成功');
                isModalOpen.value = false;
                loadDiaries();
            } else {
                showToast(data.message || '操作失败',2000);
            }
        };

        // 5. 删除
        const deleteDiary = async (id) => {
            if (!confirm('确定删除吗？')) return;
            const token = localStorage.getItem('token');
            const res = await fetch(`/api/diary/delete/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': 'Bearer ' + token }
            });
            const data = await res.json();
            if (data.code === 200) {
                showToast("删除成功");
                loadDiaries();
            }
        };

        // 6. 清空搜索
        const clearSearch = () => {
            searchKeyword.value = '';
            searchMood.value = '';
            loadDiaries();
        };

        // 7. 退出登录
        const logout = () => {
            localStorage.removeItem('token');
            window.location.href = '/api/login.html'; // 或者你的 Vue 登录页
        };

        // 8. 生命周期：初始化加载
        onMounted(() => {
            loadDiaries();
        });

        // 全局 Toast 提示函数
        function showToast(message, duration = 1500) {
            const toast = document.getElementById('toast');
            if (!toast) return;

            toast.innerText = message;
            toast.classList.add('show');

            // 设置定时器，时间到了自动隐藏
            setTimeout(() => {
                toast.classList.remove('show');
            }, duration);
        }

        // 初始化心情统计图表
        const initChart = async () => {
            // 请求后端数据
            const token = localStorage.getItem('token');
            const response = await fetch('/api/diary/statistics/mood', {
                method: 'GET',
                headers: { 'Authorization': 'Bearer ' + token }
            });
            const res = await response.json();

            console.log("后端返回的图表数据：", res);

            if (res.code !== 200 || !res.data) {
                console.error("获取统计数据失败或无数据");
                return;
            }


            // 初始化 ECharts 实例
            const chartDom = document.getElementById('moodChart');
            const myChart = echarts.init(chartDom);

            // 把后端返回的 [{mood: '开心', count: 5}, ...] 转换成 ECharts 需要的格式
            const data = res.data.map(item => {
                return {
                    name: item.mood || '未分类',
                    value: item.count
                };
            });

            // 配置项
            const option = {
                title: {
                    text: '我的心情日记统计',
                    left: 'center'
                },
                tooltip: {
                    trigger: 'item'
                },
                legend: {
                    orient: 'vertical',
                    left: 'left'
                },
                series: [
                    {
                        name: '心情分布',
                        type: 'pie',
                        radius: '50%', // 饼图大小
                        data: data,
                        emphasis: {
                            itemStyle: {
                                shadowBlur: 10,
                                shadowOffsetX: 0,
                                shadowColor: 'rgba(0, 0, 0, 0.5)'
                            }
                        }
                    }
                ]
            };

            // 渲染图表
            myChart.setOption(option);
        };

        // 返回给 HTML 使用
        return {
            diaries, isModalOpen, isEdit, searchKeyword, searchMood, formData,
            loadDiaries, openAddModal, openEditModal, saveDiary, deleteDiary, clearSearch, logout
        };
    }
}).mount('#app');

