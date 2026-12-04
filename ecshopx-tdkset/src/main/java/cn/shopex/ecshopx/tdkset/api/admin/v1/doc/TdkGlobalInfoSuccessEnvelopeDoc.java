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
 * 仅 OpenAPI 文档；获取 TDK 全局配置成功信封（标准 ApiResult）。data 三形态：
 * 保存语言切片（恒 4 键，复用 TdkGivenInfoData）；**Redis 键缺失/空/"null"/非法 JSON → 默认三键空串对象**；
 * **键存在但语言切片缺失/空 → []（空数组，与键缺失形态不同——多语言索引逻辑）**。
 * 数据源 Redis TdkGlobal_{company_id}，按 country_code（缺省 zh-CN）取切片。只读，无写副作用。
 * @Activated(routeAlias="pcdecoration.tdkglobalset.info") + 服务内菜单权限二次校验；类级 @ShopLog。
 */
@Schema(name = "TdkGlobalInfoSuccessEnvelope")
public class TdkGlobalInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "切片（4 键）/ 默认三键空串对象 / []（语言切片缺失）",
			oneOf = {TdkGivenInfoDataDoc.class, java.util.List.class})
	public Object data;
}
