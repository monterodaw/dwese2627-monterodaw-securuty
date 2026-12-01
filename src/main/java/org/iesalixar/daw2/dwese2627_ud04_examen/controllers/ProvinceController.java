package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.ProvinceDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.ProvinceDetailDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.ProvinceUpdateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Province;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.ProvinceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

/**
 * Controlador que maneja las operaciones CRUD para la entidad {@link Province}.
 */
@Controller
@RequestMapping("/provinces")
public class ProvinceController {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ProvinceService provinceService;

    /**
     * Lista paginada de provincias usando el {@link Pageable} estándar de Spring Data.
     * <p>
     * La vista trabaja con un objeto {@link Page} que contiene:
     * <ul>
     *   <li>contenido: provincias (DTOs)</li>
     *   <li>metadatos: página actual, total de páginas, total de elementos y ordenación</li>
     * </ul>
     * </p>
     *
     * @param pageable paginación/ordenación resuelta automáticamente desde la URL
     * @param model    modelo para pasar los datos a la vista
     * @param locale   configuración regional actual (i18n) para mensajes de error
     * @return plantilla Thymeleaf del listado de provincias ({@code views/province/province-list})
     */
    @GetMapping
    public String listProvinces(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale) {

        logger.info("Listando provincias page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<ProvinceDTO> listProvincesDTOs = provinceService.list(pageable);

            logger.info("Se han cargado {} provincias en la página {}.",
                    listProvincesDTOs.getNumberOfElements(), listProvincesDTOs.getNumber());

            model.addAttribute("page", listProvincesDTOs);

            // Para mantener el sort actual en los enlaces de la vista (sort=campo,asc|desc)
            String sortParam = "name,asc";
            if (listProvincesDTOs.getSort().isSorted()) {
                Sort.Order order = listProvincesDTOs.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);

        } catch (Exception e) {
            logger.error("Error al listar las provincias: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.province-controller.list.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }

        return "views/province/province-list";
    }

    /**
     * Muestra el formulario para crear una nueva provincia.
     * <p>
     * Además de un DTO vacío para el form, carga la lista de regiones para el {@code select}
     * (relación ManyToOne: Province -> Region).
     * </p>
     *
     * @param model  modelo para pasar datos a la vista
     * @param locale locale para i18n en caso de error
     * @return plantilla Thymeleaf del formulario ({@code views/province/province-form})
     */
    @GetMapping("/new")
    public String showNewForm(Model model, Locale locale) {
        logger.info("Mostrando formulario para nueva provincia.");
        try {
            model.addAttribute("province", new ProvinceCreateDTO());
            model.addAttribute("listRegions", provinceService.listRegionsForSelect());
        } catch (Exception e) {
            logger.error("Error al cargar las regiones para el formulario de provincia: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.province-controller.edit.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }
        return "views/province/province-form";
    }

    /**
     * Muestra el formulario para editar una provincia existente.
     * <p>
     * Carga el {@link ProvinceUpdateDTO} y la lista de regiones para el {@code select}.
     * </p>
     *
     * @param id     id de la provincia a editar
     * @param model  modelo para la vista
     * @param ra     mensajes flash para redirecciones
     * @param locale locale para i18n
     * @return formulario de edición o redirect si no existe
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes ra,
                               Locale locale) {

        logger.info("Mostrando formulario de edición para la provincia con ID {}", id);

        try {
            ProvinceUpdateDTO provinceDTO = provinceService.getForEdit(id);
            model.addAttribute("province", provinceDTO);
            model.addAttribute("listRegions", provinceService.listRegionsForSelect());
            return "views/province/province-form";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró la provincia con ID {}", id);
            String msg = messageSource.getMessage("msg.province-controller.edit.notfound", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/provinces";

        } catch (Exception e) {
            logger.error("Error al obtener la provincia con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.province-controller.edit.error", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/provinces";
        }
    }

    /**
     * Inserta una nueva provincia en la base de datos.
     * <p>
     * Si hay errores de validación, se vuelve a pintar el formulario y se recarga la lista de regiones
     * para que el {@code select} siga funcionando.
     * </p>
     *
     * @param provinceDTO        datos del formulario
     * @param result             resultado de validación
     * @param redirectAttributes mensajes flash
     * @param model              modelo (necesario para re-pintar el formulario si hay errores)
     * @param locale             locale para i18n
     * @return redirect al listado si OK o formulario/redirect si hay errores
     */
    @PostMapping("/insert")
    public String insertProvince(@Valid @ModelAttribute("province") ProvinceCreateDTO provinceDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model,
                                 Locale locale) {

        logger.info("Insertando nueva provincia con código {}", provinceDTO.getCode());

        try {
            if (result.hasErrors()) {
                // Recargar regiones para el select si volvemos al formulario
                model.addAttribute("listRegions", provinceService.listRegionsForSelect());
                return "views/province/province-form";
            }

            provinceService.create(provinceDTO);
            logger.info("Provincia {} insertada con éxito.", provinceDTO.getCode());
            return "redirect:/provinces";

        } catch (DuplicateResourceException ex) {
            logger.warn("El código de la provincia {} ya existe.", provinceDTO.getCode());
            String errorMessage = messageSource.getMessage("msg.province-controller.insert.codeExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/provinces/new";

        } catch (Exception e) {
            logger.error("Error al insertar la provincia {}: {}", provinceDTO.getCode(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.province-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/provinces/new";
        }
    }

    /**
     * Actualiza una provincia existente.
     * <p>
     * Si hay errores de validación, se vuelve a pintar el formulario y se recarga el {@code select} de regiones.
     * </p>
     *
     * @param provinceDTO        datos del formulario
     * @param result             resultado de validación
     * @param redirectAttributes mensajes flash
     * @param model              modelo (para re-pintar el formulario)
     * @param locale             locale para i18n
     * @return redirect al listado si OK, o redirect al edit/formulario si hay errores
     */
    @PostMapping("/update")
    public String updateProvince(@Valid @ModelAttribute("province") ProvinceUpdateDTO provinceDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model,
                                 Locale locale) {

        logger.info("Actualizando provincia con ID {}", provinceDTO.getId());

        try {
            if (result.hasErrors()) {
                model.addAttribute("listRegions", provinceService.listRegionsForSelect());
                return "views/province/province-form";
            }

            provinceService.update(provinceDTO);
            logger.info("Provincia con ID {} actualizada con éxito.", provinceDTO.getId());
            return "redirect:/provinces";

        } catch (DuplicateResourceException ex) {
            logger.warn("El código de la provincia {} ya existe para otra provincia.", provinceDTO.getCode());
            String errorMessage = messageSource.getMessage("msg.province-controller.update.codeExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/provinces/edit?id=" + provinceDTO.getId();

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró la provincia con ID {}", provinceDTO.getId());
            String notFound = messageSource.getMessage("msg.province-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/provinces";

        } catch (Exception e) {
            logger.error("Error al actualizar la provincia con ID {}: {}", provinceDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.province-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/provinces/edit?id=" + provinceDTO.getId();
        }
    }

    /**
     * Elimina una provincia.
     *
     * @param id                 id de la provincia a eliminar
     * @param redirectAttributes mensajes flash
     * @param locale             locale para i18n
     * @return redirect al listado
     */
    @PostMapping("/delete")
    public String deleteProvince(@RequestParam("id") Long id,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {

        logger.info("Eliminando provincia con ID {}", id);

        try {
            provinceService.delete(id);
            logger.info("Provincia con ID {} eliminada con éxito.", id);
            return "redirect:/provinces";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró la provincia con ID {}", id);
            String notFound = messageSource.getMessage("msg.province-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/provinces";

        } catch (Exception e) {
            logger.error("Error al eliminar la provincia con ID {}: {}", id, e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.province-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/provinces";
        }
    }

    /**
     * Muestra el detalle de una provincia específica, incluyendo su región asociada.
     *
     * @param id                 id de la provincia a consultar
     * @param model              modelo para pasar datos a la vista
     * @param redirectAttributes mensajes flash para redirecciones
     * @param locale             locale para i18n
     * @return plantilla de detalle o redirect al listado si no existe / error
     */
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Mostrando detalle de la provincia con ID {}", id);

        try {
            ProvinceDetailDTO provinceDTO = provinceService.getDetail(id);
            model.addAttribute("province", provinceDTO);
            return "views/province/province-detail";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró la provincia con ID {}", id);
            String msg = messageSource.getMessage("msg.province-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/provinces";

        } catch (Exception e) {
            logger.error("Error al obtener el detalle de la provincia {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.province-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/provinces";
        }
    }

}
