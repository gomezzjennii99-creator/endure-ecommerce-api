let categoryService;

class CategoryService {


    getAllCategories(callback)
    {
        const url = `${config.baseUrl}/categories`;

        return axios.get(url)
            .then(response => {

                // Only display Endure categories
                const categories = response.data.filter(category =>
                    [6, 7, 8, 9].includes(category.categoryId)
                );

                callback(categories);
            })
            .catch(error => {

                const data = {
                    error: "Loading categories failed."
                };

                templateBuilder.append("error", data, "errors")
            });
    }
}

document.addEventListener('DOMContentLoaded', () => {
    categoryService = new CategoryService();
});
