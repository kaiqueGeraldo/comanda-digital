import { access } from "../../../access";
import { Retry } from "../../../retry";
import { Dashboard } from "../dashboard";

export const dynamic = "force-dynamic";

export default async function Companies() {
  const user = await access("admin");
  return user ? <Dashboard name={user.name} companies /> : <Retry />;
}
