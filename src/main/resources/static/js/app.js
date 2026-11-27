const { createApp, ref, reactive, onMounted } = Vue;

createApp({
    setup() {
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
        const openEditModal = (diary) => {
            isEdit.value = true;
            formData.id = diary.id;
            formData.title = diary.title;
            formData.content = diary.content;
            formData.mood = diary.mood || '';
            isModalOpen.value = true;
        };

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

        // 返回给 HTML 使用
        return {
            diaries, isModalOpen, isEdit, searchKeyword, searchMood, formData,
            loadDiaries, openAddModal, openEditModal, saveDiary, deleteDiary, clearSearch, logout
        };
    }
}).mount('#app');

