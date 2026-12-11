package pu.fmi.modelrent.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.enums.ModelSize;

public class ModelRepositoryAssertJTest {
	ModelRepository modelRepository;
	
	@BeforeEach
	void setup() {
		modelRepository = new ModelRepository();
	}
	
	@Test
	void testFindAllReturnsAllModelsWithAssertJ() {
		List<AiModel> models = modelRepository.findAll();
		
		assertThat(models)
		.hasSize(4)
		.isNotNull()
		.isNotEmpty()
		.extracting(aiModel -> aiModel.getName())
		//.containsExactly("maritsa-small-1", "maritsa-small-2", "trakia-medium-1", "rodopi-large-1")
		.containsExactlyInAnyOrder("maritsa-small-2", "maritsa-small-1",  "rodopi-large-1", "trakia-medium-1");
	}
	
	@Test
	void testThatFindAllReturnsNoBusyModels() {
		var models = modelRepository.findAll();
		
		assertThat(models).hasSize(4).noneMatch(aiModel -> aiModel.isBusy());
	}
	
	@Test
	void testThatFindAllByUsingTuples() {
		var models = modelRepository.findAll();
		
		assertThat(models)
		.extracting(
				aiModel -> aiModel.getName(), 
				aiModel -> aiModel.getSize()
		)
		.contains(
				tuple("trakia-medium-1", ModelSize.MEDIUM),
				tuple("rodopi-large-1", ModelSize.LARGE)
		);
	}
	
	@Test
	void testThatSmallModelsExist() {
		var models = modelRepository.findAll();
		
		assertThat(models)
		.filteredOn(aiModel -> aiModel.getSize().equals(ModelSize.SMALL))
		.extracting(aiModel -> aiModel.getName())
		.containsExactlyInAnyOrder("maritsa-small-1", "maritsa-small-2");
	}
	
	@Test
	void testThatModelThatDoNotExistInTheSystemReturnsNull() {
		String modelName = "yantra-small-1";
		AiModel model = modelRepository.findByName(modelName);
		
		assertThat(model).isNull();
	}
}
