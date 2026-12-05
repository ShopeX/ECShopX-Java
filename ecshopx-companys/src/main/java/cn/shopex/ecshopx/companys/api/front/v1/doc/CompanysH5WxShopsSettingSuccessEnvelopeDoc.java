/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；门店通用配置成功响应（**非标准 ApiResult：仅 {data:...}**）。
 * **公司定位与 H5 JWT 无关**：domain query 解析公司 → 否则 common.system-main-companys-id 配置；均无 → data=[]。**方法不校验 H5_COMPANY_ID（无 401 方法分支）**。切片空 → data=[]。只读。
 */
@Schema(name = "CompanysH5WxShopsSettingSuccessEnvelope")
public class CompanysH5WxShopsSettingSuccessEnvelopeDoc {

	@Schema(description = "配置对象（4 条件键）或 []（无公司/无切片）")
	public CompanysH5WxShopsSettingDataDoc data;
}
