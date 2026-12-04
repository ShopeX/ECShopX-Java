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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步部门到店铺成功信封（标准 ApiResult）。
 * data=各处理部门的店铺服务返回行数组（新建 performInsertAndEvents / 改绑 performUpdateAndEvents 的店铺详情 Map，键由 distribution 店铺服务定义；跳过/空数组部门 → []）。
 * 副作用：INSERT distributor（占位 mobile "{id}-{parentid}-{order}"、is_ziti=true）或 UPDATE 部门绑定 + 事件。
 * @Activated(routeAlias="workwechat.report.distributor.sync")；**方法级 DINGO/DINGO_400**；POST 触发类级 @ShopLog。
 */
@Schema(name = "WorkWechatSyncDistributorSuccessEnvelope")
public class WorkWechatSyncDistributorSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店铺服务行数组（键由 distribution 店铺详情服务定义；无处理 → []）")
	public java.util.List<java.util.Map<String, Object>> data;
}
