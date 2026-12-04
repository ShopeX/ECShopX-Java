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


package cn.shopex.ecshopx.youshu.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；腾讯有数参数设置成功信封（标准 ApiResult；data=落库后配置行恒 11 键，同查询端点，**secret 明文回显**）。
 * 副作用：insert（created_at/updated_at=now）或 updateById（updated_at=now）；POST 触发类级 @ShopLog。
 * @Activated(routeAlias="dataAnalysis.youshu.setting")；类级 DINGO/DINGO_422 + unauthorized=true。
 */
@Schema(name = "YoushuSettingSaveSuccessEnvelope")
public class YoushuSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "落库后配置行（恒 11 键；见 YoushuQueryData）")
	public YoushuQueryDataDoc data;
}
