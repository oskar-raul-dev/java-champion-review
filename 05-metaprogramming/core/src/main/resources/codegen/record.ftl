package ${packageName};

public record ${name}(<#list fields as f>${f.type} ${f.name}<#sep>, </#list>) {
}
