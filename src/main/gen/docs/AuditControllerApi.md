# AuditControllerApi

All URIs are relative to *http://localhost:8887*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createAudit**](AuditControllerApi.md#createAudit) | **POST** /audits |  |
| [**getAudit**](AuditControllerApi.md#getAudit) | **GET** /audits/{id} |  |
| [**getReport**](AuditControllerApi.md#getReport) | **GET** /audits/{id}/report |  |


<a id="createAudit"></a>
# **createAudit**
> CreateAuditResponse createAudit(createAuditRequest)



### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.AuditControllerApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("http://localhost:8887");

    AuditControllerApi apiInstance = new AuditControllerApi(defaultClient);
    CreateAuditRequest createAuditRequest = new CreateAuditRequest(); // CreateAuditRequest | 
    try {
      CreateAuditResponse result = apiInstance.createAudit(createAuditRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling AuditControllerApi#createAudit");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **createAuditRequest** | [**CreateAuditRequest**](CreateAuditRequest.md)|  | |

### Return type

[**CreateAuditResponse**](CreateAuditResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: */*

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  -  |

<a id="getAudit"></a>
# **getAudit**
> GetAuditResponse getAudit(id)



### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.AuditControllerApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("http://localhost:8887");

    AuditControllerApi apiInstance = new AuditControllerApi(defaultClient);
    UUID id = UUID.randomUUID(); // UUID | 
    try {
      GetAuditResponse result = apiInstance.getAudit(id);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling AuditControllerApi#getAudit");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | **UUID**|  | |

### Return type

[**GetAuditResponse**](GetAuditResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

<a id="getReport"></a>
# **getReport**
> GetReportResponse getReport(id, format)



### Example
```java
// Import classes:
import org.openapitools.client.ApiClient;
import org.openapitools.client.ApiException;
import org.openapitools.client.Configuration;
import org.openapitools.client.models.*;
import org.openapitools.client.api.AuditControllerApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("http://localhost:8887");

    AuditControllerApi apiInstance = new AuditControllerApi(defaultClient);
    UUID id = UUID.randomUUID(); // UUID | 
    String format = "HTML"; // String | 
    try {
      GetReportResponse result = apiInstance.getReport(id, format);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling AuditControllerApi#getReport");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | **UUID**|  | |
| **format** | **String**|  | [optional] [default to HTML] |

### Return type

[**GetReportResponse**](GetReportResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

