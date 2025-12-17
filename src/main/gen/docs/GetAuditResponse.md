

# GetAuditResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** |  |  |
|**createdAt** | **OffsetDateTime** |  |  |
|**updatedAt** | **OffsetDateTime** |  |  |
|**status** | [**StatusEnum**](#StatusEnum) |  |  |
|**mode** | [**ModeEnum**](#ModeEnum) |  |  |
|**targetUrl** | **String** |  |  |
|**normalizedUrl** | **String** |  |  |
|**finalUrl** | **String** |  |  [optional] |
|**host** | **String** |  |  [optional] |
|**consentActive** | **Boolean** |  |  |
|**score** | **Integer** |  |  [optional] |
|**riskLevel** | [**RiskLevelEnum**](#RiskLevelEnum) |  |  [optional] |
|**errorCode** | **String** |  |  [optional] |
|**errorMessage** | **String** |  |  [optional] |
|**findings** | [**List&lt;FindingShortDto&gt;**](FindingShortDto.md) |  |  |



## Enum: StatusEnum

| Name | Value |
|---- | -----|
| QUEUED | &quot;QUEUED&quot; |
| RUNNING | &quot;RUNNING&quot; |
| DONE | &quot;DONE&quot; |
| FAILED | &quot;FAILED&quot; |



## Enum: ModeEnum

| Name | Value |
|---- | -----|
| PASSIVE | &quot;PASSIVE&quot; |
| ACTIVE | &quot;ACTIVE&quot; |



## Enum: RiskLevelEnum

| Name | Value |
|---- | -----|
| CRITICAL | &quot;CRITICAL&quot; |
| HIGH | &quot;HIGH&quot; |
| MEDIUM | &quot;MEDIUM&quot; |
| LOW | &quot;LOW&quot; |
| SAFE | &quot;SAFE&quot; |



