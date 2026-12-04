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
 * 仅 OpenAPI 文档；open_divided（店铺隔离白名单；Redis open_distributor_divided 内层对象透传 + status 布尔化〔仅字符串 true → true〕；无值/非对象 → {status:false,template_id:0}；Redis IO/解析失败 → 422 店铺隔离白名单设置读写失败）。
 */
@Schema(name = "CompanysH5SettingOpenDivided")
public class CompanysH5SettingOpenDividedDoc {

	@Schema(description = "开关（仅存储字符串 true → true；缺省 false）", example = "false")
	public Boolean status;

	@Schema(description = "模板 id（缺省 0；存储透传键）", example = "0")
	public Object template_id;
}
