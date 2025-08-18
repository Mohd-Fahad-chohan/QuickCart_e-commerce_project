package com.demo.service.impl;

import java.io.File;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.demo.model.Category;
import com.demo.repositiry.CategoryRepository;
import com.demo.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

	@Autowired
	private CategoryRepository categoryRepo;
	
	@Override
	public Category saveCategory(Category category) {
		
		return categoryRepo.save(category) ;
	}

	@Override
	public List<Category> getAllCategory() {
		 
		return categoryRepo.findAll();
	}

	@Override
	public Boolean existCategory(String name) {
		
		return categoryRepo.existsByName(name);
	}

	public Boolean deleteCategory(int id) {
	    Category category = categoryRepo.findById(id).orElse(null);
	    
	    if(!ObjectUtils.isEmpty(category)) {
	        // Delete the associated image file
	        String uploadDir = "src/main/resources/static/img/category_img/";
	        File file = new File(uploadDir + category.getImageName());
	        if (file.exists()) {
	            file.delete();
	        }
	        
	        // Delete from database
	        categoryRepo.delete(category);
	        return true;
	    }
	    return false;
	}

	@Override
	public Category getCategoryById(int id) {
		Category category = categoryRepo.findById(id).orElse(null);
		return category;
	}

	@Override
	public List<Category> getAllActiveCategory() {
		List<Category> categories= categoryRepo.findByIsActiveTrue();
		return categories;
	}

	
 
}
