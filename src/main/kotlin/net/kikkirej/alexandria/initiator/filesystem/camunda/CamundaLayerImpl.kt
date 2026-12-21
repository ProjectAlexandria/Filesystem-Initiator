package net.kikkirej.alexandria.initiator.filesystem.camunda

import net.kikkirej.alexandria.initiator.filesystem.Analysis
import net.kikkirej.alexandria.initiator.filesystem.Project
import net.kikkirej.alexandria.initiator.filesystem.Version
import net.kikkirej.alexandria.initiator.filesystem.config.GeneralProperties
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.io.File

@Service
class CamundaLayerImpl (@Autowired val generalProperties: GeneralProperties, restClientBuilder: RestClient.Builder) : CamundaLayer{
    private val restClient: RestClient = restClientBuilder.build()


    override fun startProcess(project: Project, version: Version, analysis: Analysis) {
        val processVariables = mapOf<String, String>(
            "project_identifier" to project.externalIdentifier,
            "version_name" to version.name,
            "source_type" to project.source.type,
            "source_name" to project.source.name,
            "path" to getFilePath(analysis))
        startProcessInstance(generalProperties.processDefintionKey, analysis.id.toString(), processVariables)
    }

    private fun getFilePath(analysis: Analysis): String {
        val upperFolder = File(generalProperties.sharedfolder);
        val analysisFolder = File(upperFolder.absolutePath + File.separator + analysis.id)
        return analysisFolder.absolutePath
    }

    /** Starts a process instance via the engine REST API (POST /process-definition/key/{key}/start). */
    private fun startProcessInstance(processDefinitionKey: String, businessKey: String, variables: Map<String, String>) {
        val body = mapOf(
            "businessKey" to businessKey,
            "variables" to variables.mapValues { mapOf("value" to it.value, "type" to "String") })
        restClient.post()
            .uri(generalProperties.camundaEndpoint.trimEnd('/') + "/process-definition/key/{key}/start", processDefinitionKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .toBodilessEntity()
    }
}
