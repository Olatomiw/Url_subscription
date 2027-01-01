package devtom.userbilling.model.utils;

import devtom.userbilling.model.response.PaginatedResponse;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModelMapperUtils {

    private static final ModelMapper modelMapper;

    static {
        modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    }


    private ModelMapperUtils() {
    }

    public static <S, D> D map(final S entity, Class<D> outClazz) {
        return modelMapper.map(entity, outClazz);
    }

    public static <S, T> T map(S source, Class<T> targetClass, String... ignoredProperties) {
        if (source == null) {
            return null;
        }

        T target = BeanUtils.instantiateClass(targetClass);
        BeanUtils.copyProperties(source, target, ignoredProperties);
        return target;
    }

    public static <S, T> List<T> mapList(List<S> sourceList, Class<T> targetClass) {
        return mapList(sourceList, targetClass, new String[0]);
    }

    public static <S, T> List<T> mapList(List<S> sourceList,
                                         Class<T> targetClass,
                                         String... ignoredProperties) {
        if (sourceList == null) {
            return null;
        }

        List<T> result = new ArrayList<>(sourceList.size());
        sourceList.forEach(source -> result.add(map(source, targetClass, ignoredProperties)));
        return result;
    }

    public static <S, T> PaginatedResponse<T> mapPage(Page<S> page, Class<T> targetClass) {
        return mapPage(page, source -> map(source, targetClass));
    }

    public static <S, T> PaginatedResponse<T> mapPage(Page<S> page, Function<S, T> mapper) {
        if (page == null) {
            return null;
        }

        Page<T> mappedPage = page.map(mapper);
        PaginatedResponse<T> response = new PaginatedResponse<>();
        response.setContent(mappedPage.getContent());
        response.setPage(mappedPage.getNumber() + 1);
        response.setSize(mappedPage.getSize());
        response.setTotalElements(mappedPage.getTotalElements());
        response.setTotalPages(mappedPage.getTotalPages());
        response.setFirst(mappedPage.isFirst());
        response.setLast(mappedPage.isLast());
        return response;
    }
}
