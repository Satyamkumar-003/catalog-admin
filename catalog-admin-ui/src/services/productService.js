import api from './api';

const productService = {
  // Categories
  getCategories: () => api.get('/catalog/categories'),
  getCategory: (id) => api.get(`/catalog/categories/${id}`),
  createCategory: (data) => api.post('/catalog/categories', data),
  updateCategory: (id, data) => api.put(`/catalog/categories/${id}`, data),
  deleteCategory: (id) => api.delete(`/catalog/categories/${id}`),

  // Subcategories
  getSubcategories: (categoryId) =>
    api.get(`/catalog/subcategories?categoryId=${categoryId}`),
  createSubcategory: (data) => api.post('/catalog/subcategories', data),

  // Departments
  getDepartments: (subcategoryId) =>
    api.get(`/catalog/departments?subcategoryId=${subcategoryId}`),
  createDepartment: (data) => api.post('/catalog/departments', data),

  // Brands
  getBrands: () => api.get('/catalog/brands'),
  createBrand: (data) => api.post('/catalog/brands', data),

  // Products
  getProducts: () => api.get('/products'),
  getProduct: (id) => api.get(`/products/${id}`),
  createProduct: (data) => api.post('/products', data),
  updateProduct: (id, data) => api.put(`/products/${id}`, data),
  deleteProduct: (id) => api.delete(`/products/${id}`),

  // SKUs
  getSkus: (productId) => api.get(`/skus?productId=${productId}`),
  getSku: (id) => api.get(`/skus/${id}`),
  createSku: (data) => api.post('/skus', data),
  updateSku: (id, data) => api.put(`/skus/${id}`, data),
  deleteSku: (id) => api.delete(`/skus/${id}`),

  // Inventory
  getInventory: (skuId) => api.get(`/inventory/${skuId}`),
  updateInventory: (skuId, data) => api.put(`/inventory/${skuId}`, data),

  // Tags
  getTagGroups: () => api.get('/tags/groups'),
  createTagGroup: (data) => api.post('/tags/groups', data),
  deleteTagGroup: (id) => api.delete(`/tags/groups/${id}`),
  getTagValues: (groupId) => api.get(`/tags/values?groupId=${groupId}`),
  createTagValue: (data) => api.post('/tags/values', data),
  deleteTagValue: (id) => api.delete(`/tags/values/${id}`),
  mapSkuTags: (data) => api.post('/tags/map', data),
  getSkusByTag: (slug) => api.get(`/tags/skus?tagValueSlug=${slug}`),

  // Bulk upload
  bulkUploadProducts: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/bulk/products', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 60000,
    });
  },

  // Audit
  getAuditLogs: (params = {}) => api.get('/audit', { params }),

  // Dashboard stats
  getDashboardStats: async () => {
    const [products, categories] = await Promise.allSettled([
      api.get('/products'),
      api.get('/catalog/categories'),
    ]);
    const productList =
      products.status === 'fulfilled' ? products.value.data?.data || [] : [];
    const categoryList =
      categories.status === 'fulfilled' ? categories.value.data?.data || [] : [];

    let totalSkus = 0;
    let lowStockCount = 0;
    for (const p of productList) {
      try {
        const skuRes = await api.get(`/skus?productId=${p.id}`);
        const skuList = skuRes.data?.data || [];
        totalSkus += skuList.length;
        for (const sku of skuList) {
          try {
            const invRes = await api.get(`/inventory/${sku.id}`);
            if (invRes.data?.data?.lowStock) lowStockCount++;
          } catch { /* skip */ }
        }
      } catch { /* skip */ }
    }

    return {
      totalProducts: productList.length,
      totalCategories: categoryList.length,
      totalSkus,
      lowStockCount,
    };
  },
};

export default productService;
