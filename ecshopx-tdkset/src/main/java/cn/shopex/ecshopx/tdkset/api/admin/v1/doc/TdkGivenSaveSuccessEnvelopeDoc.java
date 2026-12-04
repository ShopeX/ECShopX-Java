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


package cn.shopex.ecshopx.tdkset.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；TDK 特定页面保存成功信封（标准 ApiResult，**data 恒 [] 空数组**）。
 * 副作用：Redis SET TdkGiven_{type}_{company_id}（整键覆盖，仅本次语言切片+update_time=now）；
 * 成功后写操作员日志（operator_logs，含四键 params 快照）。POST 触发 @ShopLog。
 * @Activated(routeAlias="pcdecoration.tdkgivenset.save") + 服务内菜单权限二次校验。
 */
@Schema(name = "TdkGivenSaveSuccessEnvelope")
public class TdkGivenSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 [] 空数组", example = "[]")
	public java.util.List<Object> data;
}
