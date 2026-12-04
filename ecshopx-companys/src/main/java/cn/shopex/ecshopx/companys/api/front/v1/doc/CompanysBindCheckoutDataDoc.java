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
 * 仅 OpenAPI 文档；是否绑定店务 data（status/result 恒有；msg/operator 条件键）。
 * 分支：dianwu_show_status 非 true → {status:false,result:[],msg:未开启移动端显示店务端入口}；claims 无 user_id → 401 请重新登录（Dingo 401001）；无 mobile/无 operator 行 → {status:false,result:[]}；operator 命中 → operator 键（operators selectInfo 25 列 + distributors enrich，**password truthy 移除**）；distributor 类型且 distributor_ids 空 → msg 账号未绑定店铺；**副作用：无 wxa 绑定行 → 删同 appid+openid+unionid 旧行 + INSERT 新绑定**；result=8 键关系行；status=result 非空。
 */
@Schema(name = "CompanysBindCheckoutData")
public class CompanysBindCheckoutDataDoc {

	@Schema(description = "是否已绑定（result 非空）", example = "false")
	public Boolean status;

	@Schema(description = "绑定关系（8 键行见 CompanysBindCheckoutRelRow；未绑定 → []）", example = "[]")
	public Object result;

	@Schema(description = "提示（**条件键**：未开启移动端显示店务端入口 / 账号未绑定店铺）", example = "未开启移动端显示店务端入口")
	public String msg;

	@Schema(description = "运营账号（**条件键：operator 行命中**；selectInfo 25 列〔password truthy 移除〕+ distributors 数组 enrich〔formatted 店铺行〕；JSON 列解码）", nullable = true)
	public Object operator;
}
