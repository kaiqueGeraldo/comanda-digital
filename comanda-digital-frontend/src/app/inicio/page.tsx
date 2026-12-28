import { Retry } from "../../retry";
import { access } from "../../access";

export default async function Home() {
  await access("home");
  return <Retry />;
}
